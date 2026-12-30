package patisserie.model;

import java.util.Objects;

/**
 * Ingredient = une matière première (farine, beurre, sucre...).
 */
public class Ingredient {

    private int id;
    private String nom;
    private double quantiteStock; // en kg
    private double prixParKg;     // en DH

    public Ingredient(int id, String nom, double quantiteStock, double prixParKg) {
        this.id = id;
        this.nom = nom;
        this.quantiteStock = quantiteStock;
        this.prixParKg = prixParKg;
    }

    // Méthode du diagramme : vrai s'il reste moins de 1 kg
    public boolean estEnRupture() {
        return quantiteStock < 1.0;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public double getQuantiteStock() { return quantiteStock; }
    public double getPrixParKg() { return prixParKg; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ingredient autre = (Ingredient) o;
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nom + " (" + quantiteStock + " kg, " + prixParKg + " DH/kg)";
    }
}
