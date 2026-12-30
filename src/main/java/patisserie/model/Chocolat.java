package patisserie.model;

import java.time.LocalDate;

/**
 * Chocolat EST UN Produit.
 */
public final class Chocolat extends Produit {

    private static final long serialVersionUID = 1L; // version pour la sérialisation

    private double pourcentageCacao; // ex : 70.0 (%)

    public Chocolat(int id, String nom, double prix, int stock, LocalDate expiration, Categorie categorie,
                    double pourcentageCacao) {
        super(id, nom, prix, stock, expiration, categorie);
        this.pourcentageCacao = pourcentageCacao;
    }

    public double getPourcentageCacao() { return pourcentageCacao; }

    @Override
    public String getType() {
        return "Chocolat";
    }

    @Override
    public String getDescription() {
        return "cacao " + pourcentageCacao + " %";
    }
}
