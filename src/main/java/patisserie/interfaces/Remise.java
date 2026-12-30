package patisserie.interfaces;

/**
 * CONCEPT : INTERFACE FONCTIONNELLE (SAM = Single Abstract Method).
 * Elle a UNE SEULE méthode abstraite, donc on peut la créer avec une LAMBDA :
 *
 *     Remise moins10 = prix -> prix * 0.90;
 *
 * @FunctionalInterface demande au compilateur de vérifier qu'il y a bien UNE seule méthode.
 */
@FunctionalInterface
public interface Remise {

    // Reçoit un prix, renvoie le nouveau prix après la remise
    double appliquer(double prix);
}
