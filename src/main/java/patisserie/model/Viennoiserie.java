package patisserie.model;

import java.time.LocalDate;

/**
 * Viennoiserie EST UN Produit (croissant, pain au chocolat...).
 */
public final class Viennoiserie extends Produit {

    private static final long serialVersionUID = 1L; // version pour la sérialisation

    private String typePate; // le "type" du diagramme, ex : "feuilletée", "briochée"

    public Viennoiserie(int id, String nom, double prix, int stock, LocalDate expiration, Categorie categorie,
                        String typePate) {
        super(id, nom, prix, stock, expiration, categorie);
        this.typePate = typePate;
    }

    public String getTypePate() { return typePate; }

    @Override
    public String getType() {
        return "Viennoiserie";
    }

    @Override
    public String getDescription() {
        return "pâte " + typePate;
    }
}
