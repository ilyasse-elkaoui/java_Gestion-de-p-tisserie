package patisserie.ui;

import patisserie.app.DemoConcepts;
import patisserie.dao.CommandeDAO;
import patisserie.dao.ConnexionBD;
import patisserie.dao.ProduitDAO;
import patisserie.exception.PaiementInvalideException;
import patisserie.exception.ProduitIntrouvableException;
import patisserie.exception.StockInsuffisantException;
import patisserie.fichier.FichierService;
import patisserie.model.*;
import patisserie.service.PatisserieService;
import patisserie.service.StatistiqueService;
import patisserie.thread.ThreadService;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * MenuConsole = l'interface texte de l'application.
 * L'utilisateur tape un numéro, le programme fait l'action correspondante.
 *
 * Ce menu ne contient PAS la logique métier : il lit le clavier, appelle les services,
 * puis affiche le résultat.
 */
public class MenuConsole {

    private final Scanner scanner = new Scanner(System.in); // lit ce que l'utilisateur tape
    private final PatisserieService service;
    private final StatistiqueService stats = new StatistiqueService();
    private final ThreadService threads = new ThreadService();

    public MenuConsole(PatisserieService service) {
        this.service = service;
    }

    // =====================================================================
    //                          MENU PRINCIPAL
    // =====================================================================
    public void demarrer() {
        System.out.println("==============================================");
        System.out.println("   Bienvenue dans la gestion de pâtisserie");
        System.out.println("   " + service.getPatisserie());
        System.out.println("==============================================");

        int choix;
        do {
            System.out.println();
            System.out.println("------------- MENU PRINCIPAL -------------");
            System.out.println("1. Produits");
            System.out.println("2. Clients");
            System.out.println("3. Commandes");
            System.out.println("4. Statistiques (streams)");
            System.out.println("5. Fichiers (ticket, CSV, sauvegarde)");
            System.out.println("6. Threads (ventes simultanées, calcul parallèle)");
            System.out.println("7. Base de données MySQL (JDBC)");
            System.out.println("8. Démonstration des concepts Java");
            System.out.println("0. Quitter");
            choix = lireEntier("Votre choix : ");

            // switch = choisir une action selon la valeur de "choix"
            switch (choix) {
                case 1 -> menuProduits();
                case 2 -> menuClients();
                case 3 -> menuCommandes();
                case 4 -> afficherStatistiques();
                case 5 -> menuFichiers();
                case 6 -> menuThreads();
                case 7 -> menuBaseDeDonnees();
                case 8 -> DemoConcepts.lancer(service);
                case 0 -> System.out.println("Au revoir !");
                default -> System.out.println("Choix invalide, recommencez.");
            }
        } while (choix != 0); // on recommence tant que l'utilisateur ne tape pas 0
    }

    // =====================================================================
    //                              PRODUITS
    // =====================================================================
    private void menuProduits() {
        System.out.println("\n--- PRODUITS ---");
        System.out.println("1. Afficher tous les produits");
        System.out.println("2. Ajouter un produit");
        System.out.println("3. Rechercher par id");
        System.out.println("4. Rechercher par nom");
        System.out.println("5. Modifier le prix et le stock");
        System.out.println("6. Supprimer un produit");
        System.out.println("7. Le pâtissier prépare un produit");
        System.out.println("0. Retour");
        int choix = lireEntier("Votre choix : ");

        // try-catch : on attrape ici les erreurs possibles pour que le programme ne s'arrête pas
        try {
            switch (choix) {
                case 1 -> afficherProduits(service.getProduits());
                case 2 -> ajouterProduit();
                case 3 -> {
                    int id = lireEntier("Id du produit : ");
                    System.out.println(service.trouverProduit(id)); // peut lancer ProduitIntrouvableException
                }
                case 4 -> {
                    String texte = lireTexte("Nom (ou une partie) : ");
                    List<Produit> trouves = service.rechercherParNom(texte);
                    if (trouves.isEmpty()) {
                        System.out.println("Aucun produit trouvé.");
                    } else {
                        afficherProduits(trouves);
                    }
                }
                case 5 -> {
                    int id = lireEntier("Id du produit à modifier : ");
                    double prix = lireDouble("Nouveau prix (DH) : ");
                    int stock = lireEntier("Nouveau stock : ");
                    service.modifierProduit(id, prix, stock);
                    System.out.println("Produit modifié : " + service.trouverProduit(id));
                }
                case 6 -> {
                    int id = lireEntier("Id du produit à supprimer : ");
                    service.supprimerProduit(id);
                    System.out.println("Produit supprimé.");
                }
                case 7 -> {
                    int id = lireEntier("Id du produit à préparer : ");
                    int qte = lireEntier("Quantité : ");
                    service.getPatissier().preparerProduit(service.trouverProduit(id), qte);
                }
                case 0 -> { }
                default -> System.out.println("Choix invalide.");
            }
        } catch (ProduitIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage());
        } catch (IllegalArgumentException e) { // prix négatif, id déjà utilisé...
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private void afficherProduits(List<Produit> produits) {
        if (produits.isEmpty()) {
            System.out.println("(aucun produit)");
        }
        for (Produit p : produits) {
            System.out.println("  " + p); // appelle toString()
        }
    }

    private void ajouterProduit() {
        System.out.println("Type : 1 = Gâteau, 2 = Viennoiserie, 3 = Chocolat");
        int type = lireEntier("Type : ");
        if (type < 1 || type > 3) {
            System.out.println("Type invalide.");
            return;
        }
        int id = service.prochainIdProduit();
        String nom = lireTexte("Nom : ");
        double prix = lireDouble("Prix (DH) : ");
        int stock = lireEntier("Stock : ");
        int jours = lireEntier("Nombre de jours avant expiration : ");
        LocalDate expiration = LocalDate.now().plusDays(jours);

        Produit produit; // variable de type Produit : elle peut contenir un Gateau, une Viennoiserie ou un Chocolat
        if (type == 1) {
            int parts = lireEntier("Nombre de parts : ");
            String saveur = lireTexte("Saveur : ");
            produit = new Gateau(id, nom, prix, stock, expiration, service.trouverCategorie("Gâteaux"), parts, saveur);
        } else if (type == 2) {
            String pate = lireTexte("Type de pâte : ");
            produit = new Viennoiserie(id, nom, prix, stock, expiration, service.trouverCategorie("Viennoiseries"), pate);
        } else {
            double cacao = lireDouble("Pourcentage de cacao : ");
            produit = new Chocolat(id, nom, prix, stock, expiration, service.trouverCategorie("Chocolats"), cacao);
        }
        service.ajouterProduit(produit);
        System.out.println("Produit ajouté : " + produit);
    }

    // =====================================================================
    //                              CLIENTS
    // =====================================================================
    private void menuClients() {
        System.out.println("\n--- CLIENTS ---");
        System.out.println("1. Afficher les clients");
        System.out.println("2. Enregistrer un client");
        System.out.println("3. Voir les commandes d'un client");
        System.out.println("0. Retour");
        int choix = lireEntier("Votre choix : ");

        switch (choix) {
            case 1 -> {
                for (Client c : service.getClients()) {
                    System.out.println("  " + c);
                }
            }
            case 2 -> {
                String nom = lireTexte("Nom : ");
                String prenom = lireTexte("Prénom : ");
                String tel = lireTexte("Téléphone : ");
                Client c = new Client(service.prochainIdClient(), nom, prenom, tel);
                service.ajouterClient(c);
                System.out.println("Client enregistré : " + c);
            }
            case 3 -> {
                Client c = service.trouverClient(lireEntier("Id du client : "));
                if (c == null) {
                    System.out.println("Client introuvable.");
                } else if (c.getCommandes().isEmpty()) {
                    System.out.println(c.getPrenom() + " n'a pas encore de commande.");
                } else {
                    for (Commande cmd : c.getCommandes()) {
                        System.out.println("  " + cmd);
                    }
                }
            }
            case 0 -> { }
            default -> System.out.println("Choix invalide.");
        }
    }

    // =====================================================================
    //                              COMMANDES
    // =====================================================================
    private void menuCommandes() {
        System.out.println("\n--- COMMANDES ---");
        System.out.println("1. Nouvelle commande");
        System.out.println("2. Afficher toutes les commandes");
        System.out.println("0. Retour");
        int choix = lireEntier("Votre choix : ");
        if (choix == 1) {
            nouvelleCommande();
        } else if (choix == 2) {
            if (service.getCommandes().isEmpty()) {
                System.out.println("(aucune commande)");
            }
            for (Commande c : service.getCommandes()) {
                System.out.println("  " + c);
                for (Commande.LigneCommande ligne : c.getLignes()) {
                    System.out.println("      " + ligne);
                }
            }
        }
    }

    private void nouvelleCommande() {
        Client client = service.trouverClient(lireEntier("Id du client : "));
        if (client == null) {
            System.out.println("Client introuvable. Enregistrez-le d'abord (menu Clients).");
            return;
        }
        Commande commande = service.creerCommande(client);
        System.out.println("Commande #" + commande.getId() + " créée pour " + client.getPrenom());

        // On ajoute des produits jusqu'à ce que l'utilisateur tape 0
        int idProduit;
        do {
            afficherProduits(service.getProduits());
            idProduit = lireEntier("Id du produit à ajouter (0 pour terminer) : ");
            if (idProduit != 0) {
                int qte = lireEntier("Quantité : ");
                try {
                    service.ajouterALaCommande(commande, idProduit, qte);
                    System.out.println("Ajouté. Total actuel : " + commande.calculerTotal() + " DH");
                } catch (ProduitIntrouvableException | StockInsuffisantException e) { // multi-catch
                    System.out.println("Erreur : " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    System.out.println("Erreur : " + e.getMessage());
                }
            }
        } while (idProduit != 0);

        // Détail et paiement
        System.out.println("Détail de la commande :");
        for (Commande.LigneCommande ligne : commande.getLignes()) {
            System.out.println("  " + ligne);
        }
        System.out.println("Total HT : " + commande.calculerTotal() + " DH | TTC : " + commande.calculerTotalTTC() + " DH");

        if (commande.getLignes().isEmpty()) {
            System.out.println("Commande vide : pas de paiement.");
            return;
        }
        String mode = lireTexte("Mode de paiement (ESPECES, CARTE, CHEQUE) : ").toUpperCase();
        try {
            Facture facture = service.payerCommande(commande, mode);
            System.out.println("Facture : " + facture);
        } catch (PaiementInvalideException e) {
            System.out.println("Erreur : " + e.getMessage() + " (la commande reste EN_COURS)");
        }
    }

    // =====================================================================
    //                            STATISTIQUES
    // =====================================================================
    private void afficherStatistiques() {
        List<Produit> produits = service.getProduits();
        System.out.println("\n--- STATISTIQUES ---");
        System.out.println("Produits disponibles (A-Z)   : " + stats.nomsProduitsDisponibles(produits));
        System.out.print("Top 3 des plus chers         : ");
        for (Produit p : stats.top3PlusChers(produits)) {
            System.out.print(p.getNom() + " (" + p.getPrix() + " DH)  ");
        }
        System.out.println();
        System.out.println("Sans les 2 moins chers       : " + stats.sansLes2MoinsChers(produits).size() + " produits");
        System.out.println("Catégories                   : " + stats.categoriesDistinctes(produits));
        System.out.println("Produits par catégorie       : " + stats.nombreParCategorie(produits));
        System.out.println("Produits en rupture          : " + stats.nombreProduitsEnRupture(produits));
        System.out.println("Valeur totale du stock       : " + stats.valeurTotaleStock(produits) + " DH");
        System.out.printf("Prix moyen                   : %.2f DH%n", stats.prixMoyen(produits));
        // ifPresent : on affiche seulement si l'Optional contient une valeur
        stats.produitLePlusCher(produits).ifPresent(p -> System.out.println("Produit le plus cher         : " + p.getNom()));
        stats.produitLeMoinsCher(produits).ifPresent(p -> System.out.println("Produit le moins cher        : " + p.getNom()));
        System.out.println("Un produit > 200 DH ?        : " + stats.existeProduitPlusCherQue(produits, 200));
        System.out.println("Tous en stock ?              : " + stats.tousEnStock(produits));
        System.out.println("Aucun produit gratuit ?      : " + stats.aucunProduitGratuit(produits));
        stats.premierDeLaCategorie(produits, "Chocolats").ifPresent(p -> System.out.println("1er chocolat                 : " + p.getNom()));
        System.out.println("Chiffre d'affaires (reduce)  : " + stats.chiffreAffaires(service.getCommandes()) + " DH");
        System.out.println("Produits achetés (flatMap)   : " + stats.produitsAchetes(service.getClients()));
        System.out.println("Produits à refaire (peek + forEach) :");
        stats.afficherProduitsARefaire(produits);
        service.getPatisserie().getGerant().gererStock(produits, 5);
    }

    // =====================================================================
    //                              FICHIERS
    // =====================================================================
    private void menuFichiers() {
        System.out.println("\n--- FICHIERS ---");
        System.out.println("1. Écrire le ticket d'une commande (flux de caractères)");
        System.out.println("2. Exporter les produits en CSV et le relire (NIO.2 : Path, Files)");
        System.out.println("3. Copier le CSV en sauvegarde (flux d'octets)");
        System.out.println("4. Sauvegarder les produits (sérialisation)");
        System.out.println("5. Recharger les produits sauvegardés (désérialisation)");
        System.out.println("0. Retour");
        int choix = lireEntier("Votre choix : ");

        try {
            FichierService fichiers = new FichierService("donnees");
            switch (choix) {
                case 1 -> {
                    if (service.getCommandes().isEmpty()) {
                        System.out.println("Aucune commande. Créez-en une d'abord (menu Commandes).");
                        return;
                    }
                    int id = lireEntier("Id de la commande : ");
                    Commande trouvee = null;
                    for (Commande c : service.getCommandes()) {
                        if (c.getId() == id) {
                            trouvee = c;
                        }
                    }
                    if (trouvee == null) {
                        System.out.println("Commande introuvable.");
                    } else {
                        Path p = fichiers.ecrireTicket(trouvee);
                        System.out.println("Ticket écrit dans " + p.toAbsolutePath());
                        for (String ligne : fichiers.lireFichier(p)) {
                            System.out.println("  | " + ligne);
                        }
                    }
                }
                case 2 -> {
                    Path p = fichiers.exporterProduitsCSV(service.getProduits());
                    System.out.println("Fichier écrit : " + p.toAbsolutePath());
                    for (String ligne : fichiers.lireFichier(p)) {
                        System.out.println("  | " + ligne);
                    }
                }
                case 3 -> {
                    Path csv = fichiers.exporterProduitsCSV(service.getProduits());
                    Path copie = fichiers.copierFichier(csv, "produits-sauvegarde.csv");
                    System.out.println("Copie créée : " + copie.toAbsolutePath());
                }
                case 4 -> {
                    Path p = fichiers.sauvegarderProduits(service.getProduits());
                    System.out.println(service.getProduits().size() + " produits sauvegardés dans " + p.toAbsolutePath());
                }
                case 5 -> {
                    List<Produit> charges = fichiers.chargerProduits();
                    service.remplacerProduits(charges);
                    System.out.println(charges.size() + " produits rechargés.");
                    System.out.println("Remarque : la recette du Fraisier vaut maintenant "
                            + charges.get(0).getRecette() + " (attribut transient, non sauvegardé).");
                }
                case 0 -> { }
                default -> System.out.println("Choix invalide.");
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Erreur fichier : " + e.getMessage());
        }
    }

    // =====================================================================
    //                              THREADS
    // =====================================================================
    private void menuThreads() {
        System.out.println("\n--- THREADS ---");
        System.out.println("1. Deux vendeurs vendent des croissants en même temps (Thread, synchronized, Lock)");
        System.out.println("2. Valeur du stock par catégorie en parallèle (ExecutorService)");
        System.out.println("0. Retour");
        int choix = lireEntier("Votre choix : ");
        try {
            if (choix == 1) {
                Produit croissant = service.trouverProduit(4);
                threads.simulerVentes(croissant, new String[]{"Omar", "Yasmine"}, 30);
            } else if (choix == 2) {
                Map<String, Double> valeurs = threads.valeurParCategorie(service.getProduits());
                System.out.println("Résultat : " + valeurs);
            }
        } catch (ProduitIntrouvableException e) {
            System.out.println("Erreur : " + e.getMessage() + " (le croissant a été supprimé ?)");
        } catch (InterruptedException e) {
            System.out.println("Calcul interrompu.");
        }
    }

    // =====================================================================
    //                         BASE DE DONNÉES (JDBC)
    // =====================================================================
    private void menuBaseDeDonnees() {
        System.out.println("\n--- BASE DE DONNÉES MySQL ---");
        System.out.println("(XAMPP doit être lancé avec MySQL démarré)");
        System.out.println("1. Sauvegarder tous les produits dans MySQL (transaction)");
        System.out.println("2. Charger les produits depuis MySQL");
        System.out.println("3. Enregistrer toutes les commandes dans MySQL (transaction)");
        System.out.println("0. Retour");
        int choix = lireEntier("Votre choix : ");
        if (choix == 0) {
            return;
        }

        ProduitDAO produitDAO = new ProduitDAO();
        CommandeDAO commandeDAO = new CommandeDAO();

        // try-with-resources : la connexion est fermée automatiquement à la fin
        try (Connection cn = ConnexionBD.getConnexion()) {
            produitDAO.creerTableSiAbsente(cn);
            commandeDAO.creerTablesSiAbsentes(cn);

            if (choix == 1) {
                produitDAO.sauvegarderTous(cn, service.getProduits());
                System.out.println(service.getProduits().size() + " produits enregistrés dans MySQL.");
            } else if (choix == 2) {
                List<Produit> produits = produitDAO.trouverTous(cn);
                if (produits.isEmpty()) {
                    System.out.println("La table est vide : sauvegardez d'abord (choix 1).");
                } else {
                    service.remplacerProduits(produits);
                    System.out.println(produits.size() + " produits chargés depuis MySQL.");
                }
            } else if (choix == 3) {
                for (Commande c : service.getCommandes()) {
                    commandeDAO.enregistrer(cn, c);
                }
                System.out.println(commandeDAO.compter(cn) + " commande(s) dans la base.");
            }
        } catch (SQLException e) {
            System.out.println("Erreur base de données : " + e.getMessage());
            System.out.println("Vérifiez que MySQL est démarré dans XAMPP (voir le guide d'installation).");
        }
    }

    // =====================================================================
    //          LECTURE DU CLAVIER (avec gestion des saisies invalides)
    // =====================================================================

    // Lit une ligne de texte. Si l'entrée est terminée (fin de fichier), on renvoie "0".
    private String lireTexte(String message) {
        System.out.print(message);
        if (!scanner.hasNextLine()) {
            return "0";
        }
        return scanner.nextLine().trim(); // trim() enlève les espaces au début et à la fin
    }

    // Lit un nombre entier. Si l'utilisateur tape "abc", on redemande.
    private int lireEntier(String message) {
        while (true) {
            String texte = lireTexte(message);
            try {
                return Integer.parseInt(texte); // transforme "12" en 12
            } catch (NumberFormatException e) {
                System.out.println("Veuillez entrer un nombre entier.");
            }
        }
    }

    // Lit un nombre décimal (accepte 3.5 et 3,5)
    private double lireDouble(String message) {
        while (true) {
            String texte = lireTexte(message).replace(',', '.');
            try {
                return Double.parseDouble(texte);
            } catch (NumberFormatException e) {
                System.out.println("Veuillez entrer un nombre (ex : 12.5).");
            }
        }
    }
}
