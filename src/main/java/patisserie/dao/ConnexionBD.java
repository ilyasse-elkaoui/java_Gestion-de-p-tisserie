package patisserie.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ConnexionBD = ouvre une connexion à la base de données MySQL avec JDBC.
 *
 * JDBC = Java DataBase Connectivity : l'API standard de Java pour parler à une base de données.
 * Les étapes JDBC sont toujours les mêmes :
 *   1) Connection        : ouvrir la connexion   (DriverManager.getConnection)
 *   2) PreparedStatement : préparer la requête SQL avec des "?"
 *   3) execute...        : exécuter (executeQuery pour SELECT, executeUpdate pour INSERT/UPDATE/DELETE)
 *   4) ResultSet         : lire les résultats (pour un SELECT)
 *   5) close             : fermer (fait automatiquement avec try-with-resources)
 */
public class ConnexionBD {

    /*
     * Paramètres de connexion par défaut : MySQL de XAMPP sur votre machine.
     * - createDatabaseIfNotExist=true : la base "patisserie" est créée automatiquement si elle n'existe pas.
     * - Avec XAMPP, l'utilisateur est "root" et le mot de passe est vide.
     * On peut les changer sans toucher au code avec : java -Ddb.url=... -Ddb.user=... -Ddb.password=...
     */
    private static final String URL = System.getProperty("db.url",
            "jdbc:mysql://localhost:3306/patisserie?createDatabaseIfNotExist=true&serverTimezone=UTC");
    private static final String UTILISATEUR = System.getProperty("db.user", "root");
    private static final String MOT_DE_PASSE = System.getProperty("db.password", "");

    // "static" : on appelle ConnexionBD.getConnexion() sans créer d'objet
    public static Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
