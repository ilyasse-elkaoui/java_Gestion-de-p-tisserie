package patisserie.thread;

import patisserie.exception.StockInsuffisantException;
import patisserie.model.Produit;

/**
 * VenteTask = le TRAVAIL d'un vendeur : vendre un produit pièce par pièce.
 *
 * CONCEPT : RUNNABLE = une interface avec une seule méthode run().
 * On met dans run() le code que le thread va exécuter.
 */
public class VenteTask implements Runnable {

    private final String nomVendeur;
    private final Produit produit;
    private final int nombreAVendre;
    private final Caisse caisse;  // la caisse PARTAGÉE entre tous les vendeurs
    private int nombreVendus = 0; // compteur propre à ce vendeur (pas partagé)

    public VenteTask(String nomVendeur, Produit produit, int nombreAVendre, Caisse caisse) {
        this.nomVendeur = nomVendeur;
        this.produit = produit;
        this.nombreAVendre = nombreAVendre;
        this.caisse = caisse;
    }

    @Override
    public void run() {
        for (int i = 0; i < nombreAVendre; i++) {
            try {
                produit.retirerStock(1);               // méthode "synchronized" : un seul thread à la fois
                caisse.encaisser(produit.getPrix());   // méthode protégée par un Lock
                nombreVendus++;
            } catch (StockInsuffisantException e) {
                // plus de stock : ce vendeur s'arrête
                System.out.println("  " + nomVendeur + " (" + Thread.currentThread().getName()
                        + ") : plus de " + produit.getNom() + " !");
                return; // on sort de run() : le thread se termine
            }
        }
    }

    public int getNombreVendus() {
        return nombreVendus;
    }

    public String getNomVendeur() {
        return nomVendeur;
    }
}
