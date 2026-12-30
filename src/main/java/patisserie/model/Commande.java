package patisserie.model;

import patisserie.exception.StockInsuffisantException;
import patisserie.interfaces.Calculable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Commande = un achat fait par un client. Elle contient plusieurs lignes (produit + quantité).
 */
public class Commande implements Calculable {

    /**
     * CONCEPT : CLASSE INTERNE (inner class, classe membre NON statique).
     * Une LigneCommande ne peut exister QUE dans une Commande (composition dans le diagramme).
     * Elle peut lire les attributs de la commande qui la contient avec "Commande.this".
     */
    public class LigneCommande {
        private final Produit produit;
        private final int quantite;
        private final double prixUnitaire; // on garde le prix du jour de la commande

        public LigneCommande(Produit produit, int quantite) {
            this.produit = produit;
            this.quantite = quantite;
            this.prixUnitaire = produit.getPrix();
        }

        // Méthode du diagramme : sous-total de la ligne
        public double getSousTotal() {
            return quantite * prixUnitaire;
        }

        public Produit getProduit() { return produit; }
        public int getQuantite() { return quantite; }
        public double getPrixUnitaire() { return prixUnitaire; }

        @Override
        public String toString() {
            // Commande.this.id = l'id de la COMMANDE qui contient cette ligne
            return "[cmd " + Commande.this.id + "] " + quantite + " x " + produit.getNom()
                    + " à " + prixUnitaire + " DH = " + getSousTotal() + " DH";
        }
    }

    private int id;
    private LocalDate dateCommande;
    private String statut;        // "EN_COURS" ou "PAYEE"
    private final Client client;  // le client qui a passé la commande
    private final List<LigneCommande> lignes = new ArrayList<>();
    private Paiement paiement;    // 0 ou 1 paiement
    private Facture facture;      // 0 ou 1 facture

    public Commande(int id, Client client) {
        this.id = id;
        this.client = client;
        this.dateCommande = LocalDate.now(); // la date d'aujourd'hui
        this.statut = "EN_COURS";
    }

    /**
     * Ajoute un produit à la commande et retire la quantité du stock.
     * Si le stock ne suffit pas, retirerStock lance l'exception et on la "laisse passer"
     * vers l'appelant grâce à "throws".
     */
    public void ajouterProduit(Produit produit, int quantite) throws StockInsuffisantException {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }
        produit.retirerStock(quantite);                 // peut lancer StockInsuffisantException
        lignes.add(new LigneCommande(produit, quantite)); // création d'un objet de la classe interne
    }

    // Méthode du diagramme : total de la commande (boucle simple)
    @Override
    public double calculerTotal() {
        double total = 0;
        for (LigneCommande ligne : lignes) {
            total = total + ligne.getSousTotal();
        }
        return total;
    }

    // Crée la facture de la commande (calculerTotalTTC() vient de l'interface Calculable)
    public Facture genererFacture() {
        facture = new Facture("F-" + id, LocalDate.now(), calculerTotal(), calculerTotalTTC());
        return facture;
    }

    // ---------- Getters / setters ----------
    public int getId() { return id; }
    public LocalDate getDateCommande() { return dateCommande; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Client getClient() { return client; }
    public List<LigneCommande> getLignes() { return lignes; }
    public Paiement getPaiement() { return paiement; }
    public void setPaiement(Paiement paiement) { this.paiement = paiement; }
    public Facture getFacture() { return facture; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Commande autre = (Commande) o;
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Commande #" + id + " de " + client.getPrenom() + " " + client.getNom()
                + " - " + lignes.size() + " ligne(s) - total " + calculerTotal() + " DH - " + statut;
    }
}
