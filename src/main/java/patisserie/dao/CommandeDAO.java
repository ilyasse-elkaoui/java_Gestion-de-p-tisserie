package patisserie.dao;

import patisserie.model.Commande;

import java.sql.*;

/**
 * CommandeDAO = enregistre les commandes dans les tables "commande" et "ligne_commande".
 *
 * Point important : on utilise une TRANSACTION.
 * Une commande = 1 ligne dans "commande" + plusieurs lignes dans "ligne_commande" + la mise à jour du stock.
 * Soit TOUT est enregistré (commit), soit RIEN (rollback). Jamais une commande "à moitié" enregistrée.
 */
public class CommandeDAO {

    public void creerTablesSiAbsentes(Connection cn) throws SQLException {
        try (Statement st = cn.createStatement()) {
            if (!ProduitDAO.tableExiste(cn, "commande")) {
                st.executeUpdate("CREATE TABLE commande ("
                        + "id INT PRIMARY KEY, "
                        + "client_nom VARCHAR(100) NOT NULL, "
                        + "date_commande DATE NOT NULL, "
                        + "statut VARCHAR(20) NOT NULL, "
                        + "total DOUBLE NOT NULL)");
            }
            if (!ProduitDAO.tableExiste(cn, "ligne_commande")) {
                st.executeUpdate("CREATE TABLE ligne_commande ("
                        + "commande_id INT NOT NULL, "
                        + "produit_id INT NOT NULL, "
                        + "quantite INT NOT NULL, "
                        + "prix_unitaire DOUBLE NOT NULL)");
            }
        }
    }

    // Enregistre une commande complète dans une transaction
    public void enregistrer(Connection cn, Commande commande) throws SQLException {
        cn.setAutoCommit(false); // DÉBUT de la transaction
        try {
            // 1) Si la commande existe déjà (même id), on l'efface pour la réécrire
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM ligne_commande WHERE commande_id = ?")) {
                ps.setInt(1, commande.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cn.prepareStatement("DELETE FROM commande WHERE id = ?")) {
                ps.setInt(1, commande.getId());
                ps.executeUpdate();
            }

            // 2) La commande
            String sqlCommande = "INSERT INTO commande (id, client_nom, date_commande, statut, total) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = cn.prepareStatement(sqlCommande)) {
                ps.setInt(1, commande.getId());
                ps.setString(2, commande.getClient().getPrenom() + " " + commande.getClient().getNom());
                ps.setDate(3, Date.valueOf(commande.getDateCommande()));
                ps.setString(4, commande.getStatut());
                ps.setDouble(5, commande.calculerTotal());
                ps.executeUpdate();
            }

            // 3) Les lignes de la commande + la mise à jour du stock du produit
            String sqlLigne = "INSERT INTO ligne_commande (commande_id, produit_id, quantite, prix_unitaire) VALUES (?, ?, ?, ?)";
            String sqlStock = "UPDATE produit SET stock = ? WHERE id = ?";
            try (PreparedStatement psLigne = cn.prepareStatement(sqlLigne);
                 PreparedStatement psStock = cn.prepareStatement(sqlStock)) {
                for (Commande.LigneCommande ligne : commande.getLignes()) {
                    psLigne.setInt(1, commande.getId());
                    psLigne.setInt(2, ligne.getProduit().getId());
                    psLigne.setInt(3, ligne.getQuantite());
                    psLigne.setDouble(4, ligne.getPrixUnitaire());
                    psLigne.executeUpdate();

                    psStock.setInt(1, ligne.getProduit().getQuantiteStock());
                    psStock.setInt(2, ligne.getProduit().getId());
                    psStock.executeUpdate();
                }
            }

            cn.commit();   // FIN : tout est validé en une seule fois
        } catch (SQLException e) {
            cn.rollback(); // ERREUR : tout est annulé
            throw e;
        } finally {
            cn.setAutoCommit(true);
        }
    }

    // Nombre de commandes enregistrées dans la base
    public int compter(Connection cn) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement("SELECT COUNT(*) FROM commande");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1); // 1re colonne du résultat
        }
    }
}
