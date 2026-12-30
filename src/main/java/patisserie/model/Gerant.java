package patisserie.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Gerant = le chef de la pâtisserie. Il supervise les employés et surveille le stock.
 * "final" = aucune classe ne peut hériter de Gerant (obligatoire pour une fille d'une classe sealed :
 * elle doit être final, sealed ou non-sealed).
 */
public final class Gerant extends Employe {

    // Association "supervise" : 1 gérant -> plusieurs employés
    private final List<Employe> employesSupervises = new ArrayList<>();

    public Gerant(int id, String nom, String prenom, String telephone, String matricule, double salaire) {
        super(id, nom, prenom, telephone, matricule, salaire); // on construit la partie Employe
    }

    // Ajoute un employé à la liste des employés supervisés
    public void superviser(Employe e) {
        employesSupervises.add(e);
    }

    public List<Employe> getEmployesSupervises() {
        return employesSupervises;
    }

    /**
     * Méthode du diagramme : gererStock().
     * Le gérant affiche les produits dont le stock est bas (moins de "seuil" pièces).
     * On utilise ici une boucle for simple.
     */
    public void gererStock(List<Produit> produits, int seuil) {
        System.out.println("Le gérant " + prenom + " vérifie le stock (seuil = " + seuil + ") :");
        boolean toutVaBien = true;
        for (Produit p : produits) {                 // pour chaque produit p de la liste
            if (p.getQuantiteStock() < seuil) {      // si le stock est bas
                System.out.println("  -> à refaire : " + p.getNom() + " (stock " + p.getQuantiteStock() + ")");
                toutVaBien = false;
            }
        }
        if (toutVaBien) {
            System.out.println("  Tous les produits ont un stock suffisant.");
        }
    }

    // Implémentation de la méthode abstraite de Personne
    @Override
    public String getRole() {
        return "Gérant";
    }
}
