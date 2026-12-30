package patisserie.service;

import patisserie.model.*;

import java.time.LocalDate;

/**
 * DonneesDemo = crée une pâtisserie remplie avec des exemples (employés, produits, clients).
 * Comme ça, l'application n'est jamais vide au démarrage et on peut tester tout de suite.
 */
public class DonneesDemo {

    // "static" = on appelle la méthode sans créer d'objet : DonneesDemo.creerService()
    public static PatisserieService creerService() {

        // 1) Les employés
        Gerant gerant = new Gerant(1, "Alaoui", "Karim", "0600000001", "E001", 12000);
        Patissier patissier = new Patissier(2, "Bennani", "Sara", "0600000002", "E002", 8000, "Chocolat");
        Vendeur vendeur = new Vendeur(3, "Tazi", "Omar", "0600000003", "E003", 5000);

        // 2) La pâtisserie et le service
        Patisserie patisserie = new Patisserie(1, "Allada", "Casablanca", gerant);
        patisserie.getEmployes().add(patissier); // UP-CASTING : Patissier -> Employe
        patisserie.getEmployes().add(vendeur);   // UP-CASTING : Vendeur -> Employe
        gerant.superviser(patissier);
        gerant.superviser(vendeur);

        PatisserieService service = new PatisserieService(patisserie);
        Categorie gateaux = service.trouverCategorie("Gâteaux");
        Categorie viennoiseries = service.trouverCategorie("Viennoiseries");
        Categorie chocolats = service.trouverCategorie("Chocolats");

        LocalDate dans5Jours = LocalDate.now().plusDays(5);
        LocalDate dans30Jours = LocalDate.now().plusDays(30);

        // 3) Les produits (UP-CASTING : chaque Gateau / Viennoiserie / Chocolat est rangé comme un Produit)
        service.ajouterProduit(new Gateau(1, "Fraisier", 180, 4, dans5Jours, gateaux, 8, "Fraise"));
        service.ajouterProduit(new Gateau(2, "Forêt Noire", 220, 2, dans5Jours, gateaux, 10, "Chocolat cerise"));
        service.ajouterProduit(new Gateau(3, "Tarte au citron", 120, 3, dans5Jours, gateaux, 6, "Citron"));
        service.ajouterProduit(new Viennoiserie(4, "Croissant", 3.5, 50, LocalDate.now().plusDays(1), viennoiseries, "feuilletée"));
        service.ajouterProduit(new Viennoiserie(5, "Pain au chocolat", 4, 40, LocalDate.now().plusDays(1), viennoiseries, "feuilletée"));
        service.ajouterProduit(new Viennoiserie(6, "Brioche", 6, 0, LocalDate.now().plusDays(1), viennoiseries, "briochée"));
        service.ajouterProduit(new Chocolat(7, "Tablette noire", 45, 20, dans30Jours, chocolats, 70));
        service.ajouterProduit(new Chocolat(8, "Truffes", 90, 10, dans30Jours, chocolats, 55));

        // 4) Les clients
        service.ajouterClient(new Client(1, "Idrissi", "Amine", "0611111111"));
        service.ajouterClient(new Client(2, "Fassi", "Nadia", "0622222222"));

        // 5) Une recette et ses ingrédients, liés au Fraisier
        Ingredient farine = new Ingredient(1, "Farine", 25, 8);
        Ingredient beurre = new Ingredient(2, "Beurre", 0.5, 90); // moins de 1 kg -> en rupture
        Ingredient fraise = new Ingredient(3, "Fraise", 4, 40);
        Recette recette = new Recette(1, "Fraisier maison", 90);
        recette.ajouterIngredient(farine, 0.5);
        recette.ajouterIngredient(beurre, 0.25);
        recette.ajouterIngredient(fraise, 0.6);
        try {
            service.trouverProduit(1).setRecette(recette);
        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }

        // 6) Un fournisseur
        Fournisseur fournisseur = new Fournisseur(1, "Moulin du Sud", "0522000000");
        fournisseur.fournir(farine);
        fournisseur.fournir(beurre);
        fournisseur.fournir(fraise);
        patisserie.getFournisseurs().add(fournisseur);

        return service;
    }
}
