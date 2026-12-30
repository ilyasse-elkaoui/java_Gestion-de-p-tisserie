package patisserie.thread;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Caisse = l'argent encaissé, PARTAGÉ par plusieurs vendeurs (plusieurs threads).
 *
 * PROBLÈME : si deux threads font "total = total + montant" EN MÊME TEMPS,
 * l'un peut écraser le résultat de l'autre et de l'argent "disparaît".
 *
 * SOLUTION : un LOCK (verrou). Un seul thread à la fois peut passer entre lock() et unlock().
 */
public class Caisse {

    private double total = 0;
    private int nombreVentes = 0;
    private final Lock verrou = new ReentrantLock(); // le verrou

    public void encaisser(double montant) {
        verrou.lock();       // je prends le verrou (les autres threads attendent ici)
        try {
            total = total + montant;
            nombreVentes = nombreVentes + 1;
        } finally {
            verrou.unlock(); // je rends le verrou, TOUJOURS (même en cas d'erreur) grâce à finally
        }
    }

    public double getTotal() {
        return total;
    }

    public int getNombreVentes() {
        return nombreVentes;
    }
}
