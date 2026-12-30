package patisserie.model;

/**
 * Patissier = l'employé qui fabrique les produits.
 */
public final class Patissier extends Employe {

    private String specialite; // ex : "Chocolat", "Gâteaux"

    public Patissier(int id, String nom, String prenom, String telephone,
                     String matricule, double salaire, String specialite) {
        super(id, nom, prenom, telephone, matricule, salaire);
        this.specialite = specialite;
    }

    public String getSpecialite() { return specialite; }

    /**
     * Méthode du diagramme : préparer UN produit (le stock augmente de 1).
     */
    public void preparerProduit(Produit p) {
        preparerProduit(p, 1); // on appelle la deuxième version avec la quantité 1
    }

    /**
     * CONCEPT : SURCHARGE (overloading) = MÊME nom de méthode, paramètres DIFFÉRENTS.
     * Java choisit la bonne version en regardant les paramètres donnés.
     */
    public void preparerProduit(Produit p, int quantite) {
        p.ajouterStock(quantite);
        System.out.println(prenom + " a préparé " + quantite + " x " + p.getNom());
    }

    /**
     * CONCEPT : REDÉFINITION (overriding) = MÊME méthode que la classe mère, réécrite ici.
     */
    @Override
    public String getRole() {
        return "Pâtissier";
    }

    @Override
    public String toString() {
        return super.toString() + ", spécialité " + specialite;
    }
}
