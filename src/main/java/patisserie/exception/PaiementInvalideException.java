package patisserie.exception;

/**
 * Exception lancée quand un paiement est refusé (mauvais mode ou mauvais montant).
 *
 * CONCEPT : exception UNCHECKED (elle hérite de RuntimeException).
 * "Unchecked" = le compilateur NE nous oblige PAS à faire un try-catch.
 */
public class PaiementInvalideException extends RuntimeException {

    public PaiementInvalideException(String message) {
        super(message); // on donne le message à RuntimeException
    }
}
