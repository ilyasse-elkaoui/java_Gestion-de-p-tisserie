package patisserie.service;

import patisserie.exception.PaiementInvalideException;
import patisserie.exception.ProduitIntrouvableException;
import patisserie.exception.StockInsuffisantException;
import patisserie.model.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PatisserieService = la "logique métier" de l'application.
 * Le menu console et la fenêtre JavaFX ne touchent JAMAIS directement aux listes :
 * ils passent toujours par ce service. (Une seule porte d'entrée = code plus propre.)
 *
 * Il gère : les produits (ajouter, afficher, rechercher, modifier, supprimer),
 *           les clients et les commandes.
 */
public class PatisserieService {

    private final Patisserie patisserie; // le magasin (contient toutes les listes)

    // CONCEPT : MAP = un "dictionnaire" clé -> valeur. Ici : id du client -> le client.
    // LinkedHashMap garde l'ordre d'ajout.
    private final Map<Integer, Client> clientsParId = new LinkedHashMap<>();

    // Les catégories disponibles (ce sont des records)
    private final List<Categorie> categories = new ArrayList<>();

    private int compteurCommandes = 1; // pour donner un numéro à chaque nouvelle commande

    public PatisserieService(Patisserie patisserie) {
        this.patisserie = patisserie;
        categories.add(new Categorie(1, "Gâteaux"));
        categories.add(new Categorie(2, "Viennoiseries"));
        categories.add(new Categorie(3, "Chocolats"));
    }

    // =====================================================================
    //                           PRODUITS (CRUD)
    // =====================================================================

    // AJOUTER un produit (refusé si l'id existe déjà)
    public void ajouterProduit(Produit produit) {
        for (Produit p : patisserie.getProduits()) {
            if (p.getId() == produit.getId()) {
                throw new IllegalArgumentException("Un produit avec l'id " + produit.getId() + " existe déjà");
            }
        }
        patisserie.getProduits().add(produit);
    }

    // AFFICHER : renvoie la liste de tous les produits
    public List<Produit> getProduits() {
        return patisserie.getProduits();
    }

    // RECHERCHER par id : lance une exception si le produit n'existe pas
    public Produit trouverProduit(int id) throws ProduitIntrouvableException {
        for (Produit p : patisserie.getProduits()) {
            if (p.getId() == id) {
                return p; // trouvé : on le renvoie tout de suite
            }
        }
        throw new ProduitIntrouvableException(id); // pas trouvé
    }

    // RECHERCHER par nom (une partie du nom suffit, sans tenir compte des majuscules)
    public List<Produit> rechercherParNom(String texte) {
        List<Produit> resultat = new ArrayList<>();
        for (Produit p : patisserie.getProduits()) {
            if (p.getNom().toLowerCase().contains(texte.toLowerCase())) {
                resultat.add(p);
            }
        }
        return resultat;
    }

    // MODIFIER le prix et le stock d'un produit
    public void modifierProduit(int id, double nouveauPrix, int nouveauStock) throws ProduitIntrouvableException {
        Produit p = trouverProduit(id);   // peut lancer ProduitIntrouvableException
        p.setPrix(nouveauPrix);           // peut lancer IllegalArgumentException si prix <= 0
        p.setQuantiteStock(nouveauStock); // peut lancer IllegalArgumentException si stock < 0
    }

    // SUPPRIMER un produit
    public void supprimerProduit(int id) throws ProduitIntrouvableException {
        Produit p = trouverProduit(id);
        patisserie.getProduits().remove(p); // remove utilise equals() pour trouver l'objet
    }

    // Donne le prochain id libre (le plus grand id + 1)
    public int prochainIdProduit() {
        int max = 0;
        for (Produit p : patisserie.getProduits()) {
            if (p.getId() > max) {
                max = p.getId();
            }
        }
        return max + 1;
    }

    // Remplace tous les produits (utilisé après un chargement depuis un fichier ou la base de données)
    public void remplacerProduits(List<Produit> nouveaux) {
        patisserie.getProduits().clear();
        patisserie.getProduits().addAll(nouveaux);
    }

    // ---------- Catégories ----------
    public List<Categorie> getCategories() {
        return categories;
    }

    public Categorie trouverCategorie(String nom) {
        for (Categorie c : categories) {
            if (c.nom().equalsIgnoreCase(nom)) { // c.nom() : accesseur du record
                return c;
            }
        }
        return categories.get(0); // par défaut : la première catégorie
    }

    // =====================================================================
    //                              CLIENTS
    // =====================================================================

    public void ajouterClient(Client client) {
        if (clientsParId.containsKey(client.getId())) {
            throw new IllegalArgumentException("Un client avec l'id " + client.getId() + " existe déjà");
        }
        clientsParId.put(client.getId(), client); // put(clé, valeur)
        patisserie.getClients().add(client);
    }

    // Renvoie le client ou null s'il n'existe pas
    public Client trouverClient(int id) {
        return clientsParId.get(id);
    }

    public List<Client> getClients() {
        return patisserie.getClients();
    }

    public int prochainIdClient() {
        return clientsParId.size() + 1;
    }

    // =====================================================================
    //                              COMMANDES
    // =====================================================================

    // Crée une commande vide pour un client
    public Commande creerCommande(Client client) {
        Commande c = client.passerCommande(compteurCommandes);
        compteurCommandes++;
        patisserie.getCommandes().add(c);
        return c;
    }

    // Ajoute un produit (par son id) à une commande
    public void ajouterALaCommande(Commande commande, int idProduit, int quantite)
            throws ProduitIntrouvableException, StockInsuffisantException {
        Produit p = trouverProduit(idProduit);
        commande.ajouterProduit(p, quantite);
    }

    // Le premier vendeur trouvé encaisse la commande
    public Facture payerCommande(Commande commande, String mode) {
        if (commande.getLignes().isEmpty()) {
            throw new PaiementInvalideException("La commande est vide");
        }
        Vendeur vendeur = getVendeur();
        vendeur.encaisser(commande, mode); // peut lancer PaiementInvalideException
        return commande.genererFacture();
    }

    public List<Commande> getCommandes() {
        return patisserie.getCommandes();
    }

    // =====================================================================
    //                              EMPLOYÉS
    // =====================================================================

    // Cherche le premier vendeur parmi les employés (DOWN-CASTING avec pattern matching)
    public Vendeur getVendeur() {
        for (Employe e : patisserie.getEmployes()) {
            if (e instanceof Vendeur v) { // si e est un Vendeur, on l'appelle v
                return v;
            }
        }
        throw new IllegalStateException("Aucun vendeur dans la pâtisserie");
    }

    public Patissier getPatissier() {
        for (Employe e : patisserie.getEmployes()) {
            if (e instanceof Patissier p) {
                return p;
            }
        }
        throw new IllegalStateException("Aucun pâtissier dans la pâtisserie");
    }

    public Patisserie getPatisserie() {
        return patisserie;
    }
}
