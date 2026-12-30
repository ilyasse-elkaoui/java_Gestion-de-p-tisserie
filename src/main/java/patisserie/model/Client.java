package patisserie.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Client = une personne qui achète. Elle hérite DIRECTEMENT de Personne (pas de Employe).
 */
public final class Client extends Personne {

    private int pointsFidelite;                                 // points de fidélité
    private final List<Commande> commandes = new ArrayList<>(); // 1 client -> plusieurs commandes

    public Client(int id, String nom, String prenom, String telephone) {
        super(id, nom, prenom, telephone);
        this.pointsFidelite = 0; // un nouveau client commence avec 0 point
    }

    /**
     * Méthode du diagramme : passerCommande().
     * Crée une nouvelle commande vide pour ce client et lui donne 10 points.
     */
    public Commande passerCommande(int idCommande) {
        Commande c = new Commande(idCommande, this); // "this" = le client actuel
        commandes.add(c);
        pointsFidelite = pointsFidelite + 10;
        return c;
    }

    public int getPointsFidelite() { return pointsFidelite; }
    public List<Commande> getCommandes() { return commandes; }

    @Override
    public String getRole() {
        return "Client";
    }

    @Override
    public String toString() {
        return super.toString() + " - " + pointsFidelite + " points, " + commandes.size() + " commande(s)";
    }
}
