package ma.eniad.app.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class FabriqueConnexion {

    private static final Properties PROPS = new Properties();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (InputStream in = FabriqueConnexion.class.getClassLoader()
                    .getResourceAsStream("db.properties")) {
                if (in == null) {
                    throw new DonneesException("Fichier db.properties introuvable dans le classpath");
                }
                PROPS.load(in);
            }
        } catch (ClassNotFoundException e) {
            throw new DonneesException("Pilote JDBC MySQL introuvable", e);
        } catch (IOException e) {
            throw new DonneesException("Erreur lors du chargement de db.properties", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password")
        );
    }
}