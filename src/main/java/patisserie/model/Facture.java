package patisserie.model;

import java.time.LocalDate;

/**
 * Facture = le document remis au client après le paiement.
 *
 * CONCEPT : RECORD. Une facture ne doit JAMAIS changer une fois créée -> parfait pour un record
 * (ses attributs sont "final" : on ne peut plus les modifier).
 * Accesseurs créés automatiquement : numero(), dateEmission(), montantHT(), montantTTC().
 */
public record Facture(String numero, LocalDate dateEmission, double montantHT, double montantTTC) {
}
