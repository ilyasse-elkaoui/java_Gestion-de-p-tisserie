package patisserie.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Patisserie = le magasin. C'est la classe "centrale" du diagramme :
 * elle regroupe le gérant, les employés, les clients, les produits et les commandes.
 */
public class Patisserie {

    private int id;
    private String nom;
    private String adresse;
    private Gerant gerant; // "dirige" : 1 gérant -> 1 pâtisserie

    private final List<Employe> employes = new ArrayList<>();   // agrégation
    private final List<Client> clients = new ArrayList<>();     // "a pour clients"
    private final List<Produit> produits = new ArrayList<>();   // agrégation
    private final List<Commande> commandes = new ArrayList<>();
    private final List<Fournisseur> fournisseurs = new ArrayList<>();

    public Patisserie(int id, String nom, String adresse, Gerant gerant) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.gerant = gerant;
        // UP-CASTING automatique : un Gerant est rangé dans une List<Employe>
        employes.add(gerant);
    }

    /**
     * Méthode du diagramme : chiffre d'affaires = somme des commandes PAYÉES.
     */
    public double calculerChiffreAffaires() {
        double total = 0;
        for (Commande c : commandes) {
            if (c.getStatut().equals("PAYEE")) {
                total = total + c.calculerTotal();
            }
        }
        return total;
    }

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getAdresse() { return adresse; }
    public Gerant getGerant() { return gerant; }
    public List<Employe> getEmployes() { return employes; }
    public List<Client> getClients() { return clients; }
    public List<Produit> getProduits() { return produits; }
    public List<Commande> getCommandes() { return commandes; }
    public List<Fournisseur> getFournisseurs() { return fournisseurs; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Patisserie autre = (Patisserie) o;
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Pâtisserie " + nom + " (" + adresse + ") - gérant : " + gerant.getPrenom() + " " + gerant.getNom();
    }
}
