package patisserie.model;

import java.io.Serializable;

/**
 * Categorie = la catégorie d'un produit (Gâteaux, Viennoiseries, Chocolats...).
 *
 * CONCEPT : RECORD (Java 16+) = une classe faite pour TRANSPORTER des données qui ne changent pas.
 * Cette seule ligne crée AUTOMATIQUEMENT :
 *   - les attributs  private final int id;  private final String nom;
 *   - le constructeur Categorie(int id, String nom)
 *   - les accesseurs id() et nom()   (attention : pas de "get" devant !)
 *   - equals(), hashCode() et toString()
 *
 * "implements Serializable" permet de sauvegarder une catégorie dans un fichier (voir FichierService).
 */
public record Categorie(int id, String nom) implements Serializable {

    /**
     * CONSTRUCTEUR COMPACT : sert seulement à VÉRIFIER les valeurs.
     * Pas besoin d'écrire this.nom = nom : Java le fait tout seul après.
     */
    public Categorie {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire");
        }
    }
}
