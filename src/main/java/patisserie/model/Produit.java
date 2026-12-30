package patisserie.model;

import patisserie.exception.StockInsuffisantException;
import patisserie.interfaces.Remise;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Produit = tout ce que la pâtisserie vend.
 *
 * - ABSTRAITE : on ne crée jamais un "Produit" tout court, mais un Gateau, une Viennoiserie ou un Chocolat.
 * - SEALED : seules ces 3 classes ont le droit d'hériter de Produit.
 * - Serializable : un produit peut être sauvegardé dans un fichier binaire (sérialisation).
 */
public abstract sealed class Produit implements Serializable permits Gateau, Viennoiserie, Chocolat {

    // Numéro de version de la classe pour la sérialisation (évite des erreurs si la classe change)
    private static final long serialVersionUID = 1L;

    private int id;                   // numéro unique
    private String nom;               // ex : "Croissant"
    private double prix;              // prix unitaire en DH
    private int quantiteStock;        // nombre de pièces disponibles
    private LocalDate dateExpiration; // date limite de vente
    private Categorie categorie;      // association : 1 catégorie -> plusieurs produits

    /*
     * CONCEPT : TRANSIENT = cet attribut NE sera PAS sauvegardé lors de la sérialisation.
     * Après un chargement depuis le fichier, la recette vaudra null.
     * (Une recette dépend des ingrédients du jour : inutile de la sauvegarder avec le produit.)
     */
    private transient Recette recette; // association : 1 produit -> 0 ou 1 recette

    public Produit(int id, String nom, double prix, int quantiteStock, LocalDate dateExpiration, Categorie categorie) {
        this.id = id;
        this.nom = nom;
        setPrix(prix);                    // le setter vérifie que le prix est correct
        this.quantiteStock = quantiteStock;
        this.dateExpiration = dateExpiration;
        this.categorie = categorie;
    }

    // ---------- Méthodes abstraites : chaque type de produit les écrit à sa façon (POLYMORPHISME) ----------
    public abstract String getType();        // "Gâteau", "Viennoiserie" ou "Chocolat"
    public abstract String getDescription(); // détail propre à chaque type

    /**
     * Méthode du diagramme : le produit est disponible s'il y a du stock ET s'il n'est pas périmé.
     */
    public boolean verifierDisponibilite() {
        boolean enStock = quantiteStock > 0;
        boolean pasPerime = !dateExpiration.isBefore(LocalDate.now()); // pas avant aujourd'hui
        return enStock && pasPerime;
    }

    /**
     * Retire des pièces du stock (lors d'une vente).
     *
     * - "throws StockInsuffisantException" : la méthode PRÉVIENT qu'elle peut lancer cette exception.
     * - "synchronized" : si deux threads (deux vendeurs) vendent le même produit EN MÊME TEMPS,
     *   un seul à la fois peut exécuter cette méthode. Le stock ne devient jamais faux.
     */
    public synchronized void retirerStock(int quantite) throws StockInsuffisantException {
        if (quantite > quantiteStock) {
            throw new StockInsuffisantException("Stock insuffisant pour " + nom
                    + " : demandé " + quantite + ", disponible " + quantiteStock);
        }
        quantiteStock = quantiteStock - quantite;
    }

    // Ajoute des pièces au stock (quand le pâtissier prépare)
    public synchronized void ajouterStock(int quantite) {
        quantiteStock = quantiteStock + quantite;
    }

    // ---------- SURCHARGE : deux méthodes calculerPrix avec des paramètres différents ----------

    // Version 1 : prix pour une quantité
    public double calculerPrix(int quantite) {
        return prix * quantite;
    }

    // Version 2 : prix pour une quantité AVEC une remise (on peut donner une lambda)
    public double calculerPrix(int quantite, Remise remise) {
        double prixNormal = calculerPrix(quantite);
        return remise.appliquer(prixNormal);
    }

    // ---------- Getters ----------
    public int getId() { return id; }
    public String getNom() { return nom; }
    public double getPrix() { return prix; }
    public int getQuantiteStock() { return quantiteStock; }
    public LocalDate getDateExpiration() { return dateExpiration; }
    public Categorie getCategorie() { return categorie; }
    public Recette getRecette() { return recette; }

    // Nom de la catégorie (utilisé par le tableau JavaFX pour afficher une colonne "Catégorie")
    public String getNomCategorie() { return categorie.nom(); }

    // ---------- Setters (avec vérification quand c'est utile) ----------
    public void setNom(String nom) { this.nom = nom; }

    public void setPrix(double prix) {
        if (prix <= 0) {
            throw new IllegalArgumentException("Le prix doit être positif");
        }
        this.prix = prix;
    }

    public void setQuantiteStock(int quantiteStock) {
        if (quantiteStock < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif");
        }
        this.quantiteStock = quantiteStock;
    }

    public void setRecette(Recette recette) { this.recette = recette; }

    // ---------- equals / hashCode / toString ----------

    // Deux produits sont égaux s'ils ont le même id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Produit autre = (Produit) o;
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getType() + " #" + id + " : " + nom + " - " + prix + " DH - stock " + quantiteStock
                + " - " + categorie.nom() + " (" + getDescription() + ")";
    }
}
