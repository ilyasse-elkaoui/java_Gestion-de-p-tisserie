package patisserie.interfaces;

/**
 * CONCEPT : INTERFACE = un "contrat".
 * Toute classe qui écrit "implements Calculable" DOIT écrire la méthode calculerTotal().
 * Ici : Commande et Recette sont "calculables".
 */
public interface Calculable {

    // Méthode abstraite (sans corps) : chaque classe donnera sa propre version
    double calculerTotal();

    // Méthode "default" = méthode AVEC un corps dans une interface.
    // Les classes la reçoivent gratuitement sans l'écrire.
    default double calculerTotalTTC() {
        return calculerTotal() * 1.20; // on ajoute la TVA de 20 %
    }
}
