package patisserie.model;

import patisserie.interfaces.Calculable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Recette = la liste des ingrédients nécessaires pour fabriquer un produit.
 * Elle "implements Calculable" : elle DOIT donc écrire calculerTotal().
 */
public class Recette implements Calculable {

    /**
     * CONCEPT : CLASSE IMBRIQUÉE STATIQUE (static nested class).
     * C'est une classe rangée DANS une autre classe, avec le mot "static".
     * Elle n'a pas besoin d'un objet Recette pour exister.
     * On écrit son nom complet ainsi : Recette.LigneRecette
     *
     * Une LigneRecette = un ingrédient + la quantité nécessaire.
     */
    public static class LigneRecette {
        private final Ingredient ingredient;
        private final double quantite; // en kg

        public LigneRecette(Ingredient ingredient, double quantite) {
            this.ingredient = ingredient;
            this.quantite = quantite;
        }

        // Coût de cette ligne = quantité x prix au kg
        public double cout() {
            return quantite * ingredient.getPrixParKg();
        }

        public Ingredient getIngredient() { return ingredient; }
        public double getQuantite() { return quantite; }

        @Override
        public String toString() {
            return quantite + " kg de " + ingredient.getNom();
        }
    }

    private int id;
    private String nom;
    private int tempsPreparation; // en minutes
    private final List<LigneRecette> lignes = new ArrayList<>(); // composition : la recette possède ses lignes

    public Recette(int id, String nom, int tempsPreparation) {
        this.id = id;
        this.nom = nom;
        this.tempsPreparation = tempsPreparation;
    }

    // Ajoute un ingrédient à la recette
    public void ajouterIngredient(Ingredient ingredient, double quantite) {
        lignes.add(new LigneRecette(ingredient, quantite));
    }

    // Méthode du diagramme : coût total des ingrédients (boucle simple)
    public double calculerCout() {
        double total = 0;
        for (LigneRecette ligne : lignes) {
            total = total + ligne.cout();
        }
        return total;
    }

    // Implémentation de l'interface Calculable : pour une recette, le total = le coût
    @Override
    public double calculerTotal() {
        return calculerCout();
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public int getTempsPreparation() { return tempsPreparation; }
    public List<LigneRecette> getLignes() { return lignes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Recette autre = (Recette) o;
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Recette \"" + nom + "\" (" + tempsPreparation + " min, " + lignes.size() + " ingrédients)";
    }
}
