package patisserie.model;

import java.util.Objects;

/**
 * Employe = une personne qui travaille dans la pâtisserie.
 *
 * CONCEPT : HÉRITAGE -> "extends Personne" : Employe reçoit id, nom, prenom, telephone.
 * Elle est aussi abstraite et sealed : un employé est forcément Gerant, Patissier ou Vendeur.
 */
public abstract sealed class Employe extends Personne permits Gerant, Patissier, Vendeur {

    // "private" (- dans le diagramme) = visible SEULEMENT dans cette classe
    private String matricule; // ex : "E001"
    private double salaire;   // en DH

    public Employe(int id, String nom, String prenom, String telephone, String matricule, double salaire) {
        super(id, nom, prenom, telephone); // appelle le constructeur de Personne (toujours en 1re ligne)
        this.matricule = matricule;
        setSalaire(salaire);               // on passe par le setter pour profiter de la vérification
    }

    public String getMatricule() { return matricule; }
    public double getSalaire() { return salaire; }

    // Setter avec vérification : un salaire ne peut pas être négatif
    public void setSalaire(double salaire) {
        if (salaire < 0) {
            // CONCEPT : throw = "lancer" une exception pour signaler une erreur
            throw new IllegalArgumentException("Le salaire ne peut pas être négatif");
        }
        this.salaire = salaire;
    }

    // equals : deux employés sont égaux s'ils ont le même matricule
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Employe autre = (Employe) o;
        return Objects.equals(matricule, autre.matricule); // Objects.equals gère aussi le cas null
    }

    // hashCode avec le MÊME attribut que equals
    @Override
    public int hashCode() {
        return Objects.hash(matricule);
    }

    // toString : on réutilise le texte de Personne (super.toString()) et on ajoute la partie employé
    @Override
    public String toString() {
        return super.toString() + " - matricule " + matricule + ", salaire " + salaire + " DH";
    }
}
