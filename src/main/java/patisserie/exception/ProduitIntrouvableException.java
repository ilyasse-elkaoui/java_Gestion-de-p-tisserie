package patisserie.exception;

/**
 * Exception lancée quand on cherche un produit (par son id) qui n'existe pas.
 * C'est aussi une exception CHECKED (hérite de Exception).
 */
public class ProduitIntrouvableException extends Exception {

    // Constructeur : on fabrique le message à partir de l'id recherché
    public ProduitIntrouvableException(int id) {
        super("Aucun produit avec l'id " + id);
    }
}
