package patisserie;

import patisserie.dao.CommandeDAO;
import patisserie.dao.ConnexionBD;
import patisserie.dao.ProduitDAO;
import patisserie.exception.PaiementInvalideException;
import patisserie.exception.ProduitIntrouvableException;
import patisserie.exception.StockInsuffisantException;
import patisserie.fichier.FichierService;
import patisserie.model.*;
import patisserie.service.DonneesDemo;
import patisserie.service.PatisserieService;
import patisserie.service.StatistiqueService;
import patisserie.thread.Caisse;
import patisserie.thread.ThreadService;
import patisserie.util.Inventaire;

import java.nio.file.Path;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * TestsPatisserie = des tests SIMPLES écrits sans bibliothèque (pas besoin de JUnit).
 * Chaque test vérifie une fonctionnalité et affiche OK ou ÉCHEC.
 *
 * Lancer : java -cp <classes> patisserie.TestsPatisserie
 * Le test JDBC est fait seulement si MySQL (ou une autre base) répond.
 */
public class TestsPatisserie {

    private static int reussis = 0;
    private static int echoues = 0;

    // Vérifie une condition et affiche le résultat
    private static void verifier(String nom, boolean condition) {
        if (condition) {
            reussis++;
            System.out.println("[OK]     " + nom);
        } else {
            echoues++;
            System.out.println("[ÉCHEC]  " + nom);
        }
    }

    public static void main(String[] args) throws Exception {
        PatisserieService service = DonneesDemo.creerService();
        List<Produit> produits = service.getProduits();

        // ---------- equals / hashCode / toString ----------
        Client c1 = new Client(1, "A", "B", "1");
        Client c2 = new Client(1, "X", "Y", "2");
        verifier("equals : même id -> égaux", c1.equals(c2));
        verifier("hashCode : même id -> même hashCode", c1.hashCode() == c2.hashCode());
        Set<Client> set = new HashSet<>();
        set.add(c1);
        set.add(c2);
        verifier("Set refuse le doublon", set.size() == 1);
        verifier("toString contient le nom", c1.toString().contains("B A"));

        // ---------- CRUD produits ----------
        verifier("8 produits au départ", produits.size() == 8);
        service.ajouterProduit(new Chocolat(service.prochainIdProduit(), "Pralines", 60, 5,
                java.time.LocalDate.now().plusDays(10), service.trouverCategorie("Chocolats"), 40));
        verifier("ajout d'un produit", service.getProduits().size() == 9);
        boolean refuse = false;
        try {
            service.ajouterProduit(new Chocolat(9, "Doublon", 10, 1, java.time.LocalDate.now(), service.trouverCategorie("Chocolats"), 50));
        } catch (IllegalArgumentException e) {
            refuse = true;
        }
        verifier("ajout refusé si l'id existe déjà", refuse);
        service.modifierProduit(9, 65, 7);
        verifier("modification prix/stock", service.trouverProduit(9).getPrix() == 65 && service.trouverProduit(9).getQuantiteStock() == 7);
        verifier("recherche par nom", service.rechercherParNom("CROIS").size() == 1);
        service.supprimerProduit(9);
        boolean introuvable = false;
        try {
            service.trouverProduit(9);
        } catch (ProduitIntrouvableException e) {
            introuvable = true;
        }
        verifier("suppression + ProduitIntrouvableException", introuvable);
        boolean prixRefuse = false;
        try {
            service.modifierProduit(1, -5, 1);
        } catch (IllegalArgumentException e) {
            prixRefuse = true;
        }
        verifier("prix négatif refusé", prixRefuse);

        // ---------- Commandes ----------
        Client amine = service.trouverClient(1);
        Commande cmd = service.creerCommande(amine);
        service.ajouterALaCommande(cmd, 4, 4);  // 4 croissants à 3.5
        service.ajouterALaCommande(cmd, 7, 1);  // 1 tablette à 45
        verifier("total commande = 59.0", cmd.calculerTotal() == 59.0);
        verifier("total TTC = 70.8", Math.abs(cmd.calculerTotalTTC() - 70.8) < 0.001);
        verifier("stock du croissant diminué (50 -> 46)", service.trouverProduit(4).getQuantiteStock() == 46);
        boolean stockErreur = false;
        try {
            service.ajouterALaCommande(cmd, 2, 99);
        } catch (StockInsuffisantException e) {
            stockErreur = true;
        }
        verifier("StockInsuffisantException si on demande trop", stockErreur);
        boolean paiementRefuse = false;
        try {
            service.payerCommande(cmd, "BITCOIN");
        } catch (PaiementInvalideException e) {
            paiementRefuse = true;
        }
        verifier("paiement refusé (mode inconnu)", paiementRefuse && cmd.getStatut().equals("EN_COURS"));
        Facture f = service.payerCommande(cmd, "CARTE");
        verifier("paiement accepté -> statut PAYEE", cmd.getStatut().equals("PAYEE"));
        verifier("facture (record) correcte", f.numero().equals("F-" + cmd.getId()) && f.montantHT() == 59.0);
        verifier("chiffre d'affaires = 59.0", service.getPatisserie().calculerChiffreAffaires() == 59.0);
        verifier("points de fidélité +10", amine.getPointsFidelite() == 10);

        // ---------- Streams ----------
        StatistiqueService stats = new StatistiqueService();
        verifier("stream top3 -> Forêt Noire en 1er", stats.top3PlusChers(produits).get(0).getNom().equals("Forêt Noire"));
        verifier("stream count rupture = 1 (Brioche)", stats.nombreProduitsEnRupture(produits) == 1);
        verifier("stream distinct -> 3 catégories", stats.categoriesDistinctes(produits).size() == 3);
        verifier("stream reduce CA = 59.0", stats.chiffreAffaires(service.getCommandes()) == 59.0);
        verifier("stream flatMap -> 2 produits achetés", stats.produitsAchetes(service.getClients()).size() == 2);
        verifier("stream allMatch faux (Brioche à 0)", !stats.tousEnStock(produits));
        verifier("stream groupingBy", stats.nombreParCategorie(produits).get("Chocolats") == 2);

        // ---------- Généricité ----------
        Inventaire<Produit> inv = new Inventaire<>();
        List<Gateau> gateaux = new ArrayList<>();
        gateaux.add((Gateau) service.trouverProduit(1));
        inv.ajouterTous(gateaux);
        List<Object> objets = new ArrayList<>();
        inv.copierVers(objets);
        verifier("PECS : extends puis super", inv.taille() == 1 && objets.size() == 1);

        // ---------- Fichiers ----------
        FichierService fichiers = new FichierService("donnees-test");
        Path ticket = fichiers.ecrireTicket(cmd);
        verifier("ticket écrit (flux de caractères)", fichiers.lireFichier(ticket).size() == 7);
        Path csv = fichiers.exporterProduitsCSV(produits);
        verifier("CSV NIO.2 : en-tête + 8 lignes", fichiers.lireFichier(csv).size() == 9);
        Path copie = fichiers.copierFichier(csv, "copie.csv");
        verifier("copie par flux d'octets identique", java.nio.file.Files.mismatch(csv, copie) == -1);
        fichiers.sauvegarderProduits(produits);
        List<Produit> recharges = fichiers.chargerProduits();
        verifier("sérialisation : 8 produits rechargés", recharges.size() == 8 && recharges.get(0).getNom().equals("Fraisier"));
        verifier("transient : la recette n'est pas sauvegardée", produits.get(0).getRecette() != null && recharges.get(0).getRecette() == null);

        // ---------- Threads ----------
        ThreadService threads = new ThreadService();
        Produit pain = service.trouverProduit(5); // 40 pains au chocolat
        Caisse caisse = threads.simulerVentes(pain, new String[]{"A", "B", "C"}, 20); // 60 demandés, 40 en stock
        verifier("threads : stock jamais négatif (0)", pain.getQuantiteStock() == 0);
        verifier("threads : 40 ventes exactement", caisse.getNombreVentes() == 40);
        verifier("threads : caisse juste (160 DH)", caisse.getTotal() == 160.0);
        Map<String, Double> valeurs = threads.valeurParCategorie(produits);
        verifier("ExecutorService : 3 catégories calculées", valeurs.size() == 3);

        // ---------- JDBC (seulement si une base répond) ----------
        try (Connection cn = ConnexionBD.getConnexion()) {
            ProduitDAO dao = new ProduitDAO();
            CommandeDAO cdao = new CommandeDAO();
            dao.creerTableSiAbsente(cn);
            cdao.creerTablesSiAbsentes(cn);
            dao.sauvegarderTous(cn, produits);
            List<Produit> lus = dao.trouverTous(cn);
            verifier("JDBC : 8 produits relus", lus.size() == 8);
            verifier("JDBC : type recréé (Gateau)", lus.get(0) instanceof Gateau g && g.getNbParts() == 8);
            verifier("JDBC : type recréé (Chocolat)", lus.get(6) instanceof Chocolat ch && ch.getPourcentageCacao() == 70);
            lus.get(3).setPrix(4.0);
            verifier("JDBC : UPDATE", dao.mettreAJour(cn, lus.get(3)) == 1);
            verifier("JDBC : DELETE", dao.supprimer(cn, 8) == 1 && dao.trouverTous(cn).size() == 7);
            cdao.enregistrer(cn, cmd);
            cdao.enregistrer(cn, cmd); // 2e fois : remplace, ne duplique pas
            verifier("JDBC : transaction commande", cdao.compter(cn) == 1);

            // Transaction annulée : on insère un produit dont l'id existe déjà -> erreur -> rollback
            List<Produit> avecDoublon = new ArrayList<>(produits);
            avecDoublon.add(produits.get(0));
            boolean erreur = false;
            try {
                dao.sauvegarderTous(cn, avecDoublon);
            } catch (java.sql.SQLException e) {
                erreur = true;
            }
            verifier("JDBC : rollback -> la table n'a pas changé (7 produits)", erreur && dao.trouverTous(cn).size() == 7);
        } catch (java.sql.SQLException e) {
            System.out.println("[IGNORÉ] JDBC : aucune base disponible (" + e.getMessage() + ")");
        }

        System.out.println("\nRésultat : " + reussis + " test(s) réussi(s), " + echoues + " échec(s).");
        if (echoues > 0) {
            System.exit(1);
        }
    }
}
