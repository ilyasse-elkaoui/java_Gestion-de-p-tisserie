package patisserie.model;

import patisserie.exception.PaiementInvalideException;

/**
 * Vendeur = l'employé qui encaisse l'argent des commandes.
 */
public final class Vendeur extends Employe {

    public Vendeur(int id, String nom, String prenom, String telephone, String matricule, double salaire) {
        super(id, nom, prenom, telephone, matricule, salaire);
    }

    /**
     * Méthode du diagramme : encaisser(c : Commande).
     * Le vendeur crée le paiement, le vérifie, puis marque la commande comme payée.
     */
    public void encaisser(Commande commande, String mode) {
        double montantAttendu = commande.calculerTotal(); // variable locale

        /*
         * CONCEPT : CLASSE LOCALE = une classe écrite À L'INTÉRIEUR d'une méthode.
         * Elle n'existe que dans cette méthode.
         * Elle peut lire la variable locale "montantAttendu" car celle-ci ne change jamais
         * (on dit qu'elle est "effectivement finale").
         */
        class VerificateurPaiement {
            boolean estCorrect(Paiement p) {
                return p.getMontant() == montantAttendu && p.valider();
            }
        }

        Paiement paiement = new Paiement(montantAttendu, mode);      // on crée le paiement
        VerificateurPaiement verif = new VerificateurPaiement();     // objet de la classe locale

        if (!verif.estCorrect(paiement)) {
            // exception UNCHECKED : pas obligé de la déclarer avec throws
            throw new PaiementInvalideException("Paiement refusé : mode \"" + mode + "\" non accepté");
        }

        commande.setPaiement(paiement); // on lie le paiement à la commande
        commande.setStatut("PAYEE");    // la commande est maintenant payée
        System.out.println(prenom + " a encaissé " + montantAttendu + " DH (" + mode + ")");
    }

    @Override
    public String getRole() {
        return "Vendeur";
    }
}
