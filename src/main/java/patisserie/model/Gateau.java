package patisserie.model;

import java.time.LocalDate;

/**
 * Gateau EST UN Produit (héritage). "final" = pas de classe fille.
 */
public final class Gateau extends Produit {

    private static final long serialVersionUID = 1L; // version pour la sérialisation

    private int nbParts;   // nombre de parts
    private String saveur; // ex : "Fraise"

    public Gateau(int id, String nom, double prix, int stock, LocalDate expiration, Categorie categorie,
                  int nbParts, String saveur) {
        super(id, nom, prix, stock, expiration, categorie); // on construit la partie Produit
        this.nbParts = nbParts;
        this.saveur = saveur;
    }

    public int getNbParts() { return nbParts; }
    public String getSaveur() { return saveur; }

    // Méthode qui existe SEULEMENT dans Gateau (utile pour montrer le down-casting)
    public double prixParPart() {
        return getPrix() / nbParts;
    }

    @Override
    public String getType() {
        return "Gâteau";
    }

    @Override
    public String getDescription() {
        return nbParts + " parts, saveur " + saveur;
    }
}
