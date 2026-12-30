package patisserie.model;

import java.util.Objects;
import java.util.Set;

/**
 * Paiement = l'argent donné par le client pour une commande.
 */
public class Paiement {

    /*
     * CONCEPT : SET = une collection SANS doublons.
     * "static final" = une seule constante partagée par tous les objets Paiement.
     */
    private static final Set<String> MODES_ACCEPTES = Set.of("ESPECES", "CARTE", "CHEQUE");

    private final double montant;
    private final String mode;

    public Paiement(double montant, String mode) {
        this.montant = montant;
        this.mode = mode;
    }

    // Méthode du diagramme : le paiement est valide si le montant est positif et le mode accepté
    public boolean valider() {
        return montant > 0 && MODES_ACCEPTES.contains(mode);
    }

    public double getMontant() { return montant; }
    public String getMode() { return mode; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Paiement autre = (Paiement) o;
        return Double.compare(montant, autre.montant) == 0 && Objects.equals(mode, autre.mode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(montant, mode);
    }

    @Override
    public String toString() {
        return "Paiement de " + montant + " DH par " + mode;
    }
}
