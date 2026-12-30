package patisserie.exception; // le package = le dossier où se trouve ce fichier

/**
 * Exception lancée quand on veut vendre plus de produits qu'il n'y en a en stock.
 *
 * CONCEPT : exception CHECKED (elle hérite de Exception).
 * "Checked" = le compilateur OBLIGE celui qui appelle la méthode à la gérer
 * (avec try-catch) ou à la déclarer (avec throws).
 */
public class StockInsuffisantException extends Exception {

    // Constructeur : on reçoit le message d'erreur
    public StockInsuffisantException(String message) {
        super(message); // super(...) envoie le message à la classe mère Exception
    }
}
