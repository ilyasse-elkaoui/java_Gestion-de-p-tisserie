package patisserie.dao;

import patisserie.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ProduitDAO = toutes les requêtes SQL sur la table "produit".
 *
 * DAO = Data Access Object : une classe qui s'occupe UNIQUEMENT de la base de données.
 * Le reste du programme ne voit jamais de SQL : il appelle seulement inserer(), trouverTous()...
 *
 * Comme Gateau, Viennoiserie et Chocolat n'ont pas les mêmes attributs, la table a 2 colonnes "détail" :
 *   - Gateau       : detail_texte = saveur,     detail_nombre = nbParts
 *   - Viennoiserie : detail_texte = type de pâte, detail_nombre = 0
 *   - Chocolat     : detail_texte = "",         detail_nombre = pourcentage de cacao
 */
public class ProduitDAO {

    // Crée la table si elle n'existe pas encore (même requête que dans database/patisserie.sql)
    public void creerTableSiAbsente(Connection cn) throws SQLException {
        if (tableExiste(cn, "produit")) {
            return; // la table existe déjà : rien à faire
        }
        String sql = "CREATE TABLE produit ("
                + "id INT PRIMARY KEY, "
                + "type_produit VARCHAR(20) NOT NULL, "
                + "nom VARCHAR(100) NOT NULL, "
                + "prix DOUBLE NOT NULL, "
                + "stock INT NOT NULL, "
                + "date_expiration DATE NOT NULL, "
                + "categorie VARCHAR(50) NOT NULL, "
                + "detail_texte VARCHAR(50), "
                + "detail_nombre DOUBLE)";
        try (Statement st = cn.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    // INSERT : ajoute un produit dans la table
    public void inserer(Connection cn, Produit p) throws SQLException {
        String sql = "INSERT INTO produit (id, type_produit, nom, prix, stock, date_expiration, categorie, "
                + "detail_texte, detail_nombre) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // PreparedStatement : les "?" sont remplacés par les vraies valeurs avec setInt, setString...
        // C'est plus SÛR (protège contre l'injection SQL) et plus simple que de coller des chaînes.
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, p.getId());               // 1er "?"
            ps.setString(2, p.getType());          // 2e "?"
            ps.setString(3, p.getNom());
            ps.setDouble(4, p.getPrix());
            ps.setInt(5, p.getQuantiteStock());
            ps.setDate(6, Date.valueOf(p.getDateExpiration())); // LocalDate -> java.sql.Date
            ps.setString(7, p.getCategorie().nom());

            // Les colonnes "détail" dépendent du vrai type du produit (DOWN-CASTING + pattern matching)
            if (p instanceof Gateau g) {
                ps.setString(8, g.getSaveur());
                ps.setDouble(9, g.getNbParts());
            } else if (p instanceof Viennoiserie v) {
                ps.setString(8, v.getTypePate());
                ps.setDouble(9, 0);
            } else if (p instanceof Chocolat c) {
                ps.setString(8, "");
                ps.setDouble(9, c.getPourcentageCacao());
            }
            ps.executeUpdate(); // exécute l'INSERT
        }
    }

    // SELECT : lit tous les produits de la table et recrée les objets Java
    public List<Produit> trouverTous(Connection cn) throws SQLException {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produit ORDER BY id";
        try (PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {   // ResultSet = le tableau des résultats

            while (rs.next()) {                    // next() passe à la ligne suivante (false à la fin)
                int id = rs.getInt("id");
                String type = rs.getString("type_produit");
                String nom = rs.getString("nom");
                double prix = rs.getDouble("prix");
                int stock = rs.getInt("stock");
                java.time.LocalDate expiration = rs.getDate("date_expiration").toLocalDate();
                Categorie categorie = new Categorie(0, rs.getString("categorie"));
                String texte = rs.getString("detail_texte");
                double nombre = rs.getDouble("detail_nombre");

                // On recrée le bon type d'objet selon la colonne type_produit
                Produit p;
                if (type.equals("Gâteau")) {
                    p = new Gateau(id, nom, prix, stock, expiration, categorie, (int) nombre, texte);
                } else if (type.equals("Viennoiserie")) {
                    p = new Viennoiserie(id, nom, prix, stock, expiration, categorie, texte);
                } else {
                    p = new Chocolat(id, nom, prix, stock, expiration, categorie, nombre);
                }
                produits.add(p);
            }
        }
        return produits;
    }

    // UPDATE : modifie le prix et le stock d'un produit
    public int mettreAJour(Connection cn, Produit p) throws SQLException {
        String sql = "UPDATE produit SET prix = ?, stock = ? WHERE id = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDouble(1, p.getPrix());
            ps.setInt(2, p.getQuantiteStock());
            ps.setInt(3, p.getId());
            return ps.executeUpdate(); // renvoie le nombre de lignes modifiées
        }
    }

    // DELETE : supprime un produit par son id
    public int supprimer(Connection cn, int id) throws SQLException {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    /**
     * Sauvegarde TOUS les produits dans une TRANSACTION :
     * on vide la table puis on insère chaque produit.
     * Si une seule insertion échoue -> rollback : la table revient comme avant (rien n'est perdu).
     */
    public void sauvegarderTous(Connection cn, List<Produit> produits) throws SQLException {
        cn.setAutoCommit(false); // début de la transaction : rien n'est validé automatiquement
        try {
            try (Statement st = cn.createStatement()) {
                st.executeUpdate("DELETE FROM produit");
            }
            for (Produit p : produits) {
                inserer(cn, p);
            }
            cn.commit();         // tout s'est bien passé : on VALIDE toutes les requêtes
        } catch (SQLException e) {
            cn.rollback();       // une erreur : on ANNULE toutes les requêtes de la transaction
            throw e;             // on relance l'erreur pour prévenir l'appelant
        } finally {
            cn.setAutoCommit(true); // on remet le mode normal
        }
    }

    // Vérifie si une table existe (on teste en minuscules et en majuscules selon la base)
    static boolean tableExiste(Connection cn, String nom) throws SQLException {
        DatabaseMetaData meta = cn.getMetaData();
        try (ResultSet rs1 = meta.getTables(null, null, nom, null);
             ResultSet rs2 = meta.getTables(null, null, nom.toUpperCase(), null)) {
            return rs1.next() || rs2.next();
        }
    }
}
