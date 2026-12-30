package patisserie.model;

import java.util.Objects; // petite classe utile pour écrire equals() et hashCode()

/**
 * Personne = la classe mère de tous les humains du projet (employés et clients).
 *
 * CONCEPT : classe ABSTRAITE -> on ne peut PAS écrire "new Personne(...)".
 *           Elle sert seulement de modèle pour ses classes filles.
 * CONCEPT : classe SEALED (scellée) -> SEULES les classes écrites après "permits"
 *           ont le droit d'hériter de Personne : Employe et Client.
 */
public abstract sealed class Personne permits Employe, Client {

    // "protected" (# dans le diagramme) = visible dans cette classe, ses filles et le package
    protected int id;          // numéro unique de la personne
    protected String nom;      // nom de famille
    protected String prenom;   // prénom
    protected String telephone;// numéro de téléphone

    // Constructeur : les classes filles l'appellent avec super(...)
    public Personne(int id, String nom, String prenom, String telephone) {
        this.id = id;               // this.id = l'attribut ; id = le paramètre
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
    }

    // Méthode ABSTRAITE : pas de corps ici. Chaque classe fille DOIT l'écrire.
    public abstract String getRole();

    // ----- Getters : la seule façon de LIRE les attributs depuis l'extérieur (encapsulation) -----
    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }

    // ----- Setter : la seule façon de MODIFIER le téléphone depuis l'extérieur -----
    public void setTelephone(String telephone) { this.telephone = telephone; }

    /**
     * REDÉFINITION de equals() : deux personnes sont égales si elles ont le même id.
     * (Par défaut, Java compare seulement l'adresse mémoire des objets.)
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                                // même objet en mémoire
        if (o == null || getClass() != o.getClass()) return false; // null ou classe différente
        Personne autre = (Personne) o;                             // DOWN-CASTING Object -> Personne
        return id == autre.id;                                     // on compare les id
    }

    /**
     * RÈGLE : si on redéfinit equals(), on DOIT redéfinir hashCode() avec les MÊMES attributs.
     * HashSet et HashMap utilisent hashCode() pour ranger les objets.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // REDÉFINITION de toString() : le texte affiché par System.out.println(personne)
    @Override
    public String toString() {
        // getRole() est POLYMORPHE : Java appelle la version de la vraie classe (Client, Gerant...)
        return getRole() + " #" + id + " : " + prenom + " " + nom + " (tél. " + telephone + ")";
    }
}
