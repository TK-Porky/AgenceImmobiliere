package cm.agence.dao;

import cm.agence.util.ConfigUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe de base JDBC compatible Tomcat 10 (sans JNDI).
 *
 * <p>Paramètres configurables via propriétés JVM (-D) ou valeurs par défaut :
 * <ul>
 *   <li>{@code db.url}      — URL JDBC   (défaut : localhost:3306/agence_immobiliere)</li>
 *   <li>{@code db.user}     — Utilisateur (défaut : root)</li>
 *   <li>{@code db.password} — Mot de passe (défaut : vide)</li>
 * </ul>
 */
public abstract class GenericDAO {

    private static final String URL = ConfigUtil.getProperty(
        "db.url",
        "jdbc:mysql://localhost:3306/agence_immobiliere" +
        "?createDatabaseIfNotExist=true" +
        "&serverTimezone=UTC" +
        "&useSSL=false" +
        "&allowPublicKeyRetrieval=true"
    );

    private static final String USER     = ConfigUtil.getProperty("db.user",     "root");
    private static final String PASSWORD = ConfigUtil.getProperty("db.password", "");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                "Driver MySQL introuvable. Vérifiez mysql-connector-j dans WEB-INF/lib. " + e);
        }
    }

    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
