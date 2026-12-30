package patisserie.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Fournisseur = l'entreprise qui vend les ingrédients à la pâtisserie.
 */
public class Fournisseur {

    private int id;
    private String nom;
    private String telephone;
    private final List<Ingredient> ingredientsFournis = new ArrayList<>(); // association "fournit"

    public Fournisseur(int id, String nom, String telephone) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
    }

    public void fournir(Ingredient ingredient) {
        ingredientsFournis.add(ingredient);
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getTelephone() { return telephone; }
    public List<Ingredient> getIngredientsFournis() { return ingredientsFournis; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Fournisseur autre = (Fournisseur) o;
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Fournisseur " + nom + " (tél. " + telephone + ", " + ingredientsFournis.size() + " ingrédients)";
    }
}
