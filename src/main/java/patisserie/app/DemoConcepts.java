package patisserie.app;

import patisserie.exception.StockInsuffisantException;
import patisserie.interfaces.Remise;
import patisserie.model.*;
import patisserie.service.PatisserieService;
import patisserie.util.Inventaire;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * DemoConcepts = une démonstration rapide de chaque concept du syllabus,
 * à lancer devant l'enseignant (menu 8).
 * Chaque partie affiche un titre puis montre le concept en action.
 */
public class DemoConcepts {

    private static void titre(String texte) {
        System.out.println("\n===== " + texte + " =====");
    }

    public static void lancer(PatisserieService service) {
        List<Produit> produits = service.getProduits();

        // ------------------------------------------------------------------
        titre("1. Objets, encapsulation, toString()");
        // ------------------------------------------------------------------
        Client client = new Client(99, "Demo", "Yassine", "0699999999"); // un OBJET créé avec new
        System.out.println(client);                                      // toString() redéfini
        System.out.println("Nom lu avec un getter : " + client.getNom()); // encapsulation : attribut private + getter

        // ------------------------------------------------------------------
        titre("2. equals() et hashCode() avec un Set");
        // ------------------------------------------------------------------
        Set<Client> ensemble = new HashSet<>();
        ensemble.add(new Client(1, "Idrissi", "Amine", "0611111111"));
        ensemble.add(new Client(1, "Idrissi", "Amine", "0700000000")); // même id -> égal -> refusé par le Set
        ensemble.add(new Client(2, "Fassi", "Nadia", "0622222222"));
        System.out.println("3 ajouts dans le Set, taille = " + ensemble.size() + " (le doublon est refusé)");

        // ------------------------------------------------------------------
        titre("3. Record et constructeur compact");
        // ------------------------------------------------------------------
        Categorie cat = new Categorie(1, "Gâteaux");
        System.out.println(cat + " -> accesseur nom() = " + cat.nom());
        System.out.println("equals automatique : " + cat.equals(new Categorie(1, "Gâteaux")));
        try {
            new Categorie(5, "");
        } catch (IllegalArgumentException e) {
            System.out.println("Constructeur compact : " + e.getMessage());
        }

        // ------------------------------------------------------------------
        titre("4. Classe abstraite + sealed + polymorphisme");
        // ------------------------------------------------------------------
        // Produit p = new Produit(...);  -> IMPOSSIBLE : Produit est abstraite
        for (Produit p : produits) {
            // getType() et getDescription() appellent la version de la VRAIE classe
            System.out.println("  " + p.getType() + " -> " + p.getDescription());
        }

        // ------------------------------------------------------------------
        titre("5. Up-casting et down-casting avec pattern matching");
        // ------------------------------------------------------------------
        Produit produit = new Gateau(50, "Opéra", 200, 1, LocalDate.now().plusDays(3), cat, 10, "Café"); // UP-CASTING
        // produit.prixParPart();  -> IMPOSSIBLE : le type de la variable est Produit
        if (produit instanceof Gateau g) {                      // DOWN-CASTING sûr (pattern matching)
            System.out.println("Prix par part de l'" + g.getNom() + " : " + g.prixParPart() + " DH");
        }
        Gateau g2 = (Gateau) produit;                           // DOWN-CASTING "classique" avec un cast
        System.out.println("Cast classique : " + g2.getSaveur());

        // ------------------------------------------------------------------
        titre("6. Redéfinition (override) vs surcharge (overload)");
        // ------------------------------------------------------------------
        List<Personne> personnes = new ArrayList<>(service.getPatisserie().getEmployes()); // up-casting Employe -> Personne
        personnes.add(client);
        for (Personne pers : personnes) {
            System.out.println("  " + pers.getPrenom() + " est " + pers.getRole()); // REDÉFINITION de getRole()
        }
        System.out.println("calculerPrix(3)          = " + produit.calculerPrix(3));            // SURCHARGE version 1
        System.out.println("calculerPrix(3, -10%)    = " + produit.calculerPrix(3, p -> p * 0.9)); // SURCHARGE version 2

        // ------------------------------------------------------------------
        titre("7. Interface fonctionnelle, lambdas, classe anonyme");
        // ------------------------------------------------------------------
        Remise moins10 = prix -> prix * 0.90;                 // LAMBDA
        Remise moins20Dh = new Remise() {                     // CLASSE ANONYME (même chose, en plus long)
            @Override
            public double appliquer(double prix) {
                return Math.max(0, prix - 20);
            }
        };
        System.out.println("200 DH avec -10 %   : " + moins10.appliquer(200));
        System.out.println("200 DH avec -20 DH  : " + moins20Dh.appliquer(200));

        // Les 4 interfaces fonctionnelles de base de Java
        Predicate<Produit> estCher = p -> p.getPrix() > 100;               // boolean test(T)
        Function<Produit, String> etiquette = p -> p.getNom() + " : " + p.getPrix() + " DH"; // R apply(T)
        Consumer<String> afficher = texte -> System.out.println("  > " + texte);           // void accept(T)
        Supplier<Client> nouveauClient = () -> new Client(100, "Nouveau", "Client", "-"); // T get()
        for (Produit p : produits) {
            if (estCher.test(p)) {
                afficher.accept(etiquette.apply(p));
            }
        }
        System.out.println("Supplier : " + nouveauClient.get().getNom());

        // ------------------------------------------------------------------
        titre("8. Classes imbriquées (statique, interne, locale)");
        // ------------------------------------------------------------------
        Recette.LigneRecette ligneRecette = new Recette.LigneRecette(new Ingredient(9, "Sucre", 10, 12), 0.2); // STATIQUE
        System.out.println("Classe imbriquée statique : " + ligneRecette + " -> coût " + String.format("%.2f", ligneRecette.cout()) + " DH");
        Commande cmd = new Commande(500, client);
        Commande.LigneCommande ligne = cmd.new LigneCommande(produit, 1); // INTERNE : il faut un objet Commande
        System.out.println("Classe interne : " + ligne);
        System.out.println("Classe locale : voir Vendeur.encaisser() (classe VerificateurPaiement)");

        // ------------------------------------------------------------------
        titre("9. Exceptions : throw, throws, try-catch-finally");
        // ------------------------------------------------------------------
        try {
            cmd.ajouterProduit(produit, 5); // stock = 1 -> StockInsuffisantException
            System.out.println("Cette ligne n'est jamais affichée");
        } catch (StockInsuffisantException e) {
            System.out.println("Exception attrapée : " + e.getMessage());
        } finally {
            System.out.println("finally : s'exécute toujours");
        }

        // ------------------------------------------------------------------
        titre("10. Généricité et PECS");
        // ------------------------------------------------------------------
        Inventaire<Produit> inventaire = new Inventaire<>();
        List<Gateau> gateaux = new ArrayList<>();
        for (Produit p : produits) {
            if (p instanceof Gateau g) {
                gateaux.add(g);
            }
        }
        inventaire.ajouterTous(gateaux);          // ? extends Produit : on accepte une List<Gateau>
        List<Object> boite = new ArrayList<>();
        inventaire.copierVers(boite);             // ? super Produit : on copie dans une List<Object>
        System.out.println("Inventaire<Produit> : " + inventaire.taille() + " gâteaux, copiés dans une List<Object> : " + boite.size());
        Inventaire.afficher("Recherche avec un Predicate (prix < 150) :", inventaire.rechercher(p -> p.getPrix() < 150));

        // ------------------------------------------------------------------
        titre("11. Collections : List, Set, Map");
        // ------------------------------------------------------------------
        Map<String, Integer> stockParNom = new HashMap<>();
        for (Produit p : produits) {
            stockParNom.put(p.getNom(), p.getQuantiteStock());
        }
        System.out.println("List : " + produits.size() + " produits | Set : " + ensemble.size()
                + " clients | Map stock du Croissant = " + stockParNom.get("Croissant"));

        System.out.println("\n(Streams : menu 4 | Fichiers : menu 5 | Threads : menu 6 | JDBC : menu 7 | JavaFX : application graphique)");
    }
}
