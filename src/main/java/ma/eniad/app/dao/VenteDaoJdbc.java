package ma.eniad.app.dao;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

@Stateless
public class VenteDaoJdbc implements VenteDao {

    @Resource(lookup = "java:comp/env/jdbc/boutique")
    private DataSource dataSource;

    @PostConstruct
    public void init() {
        if (this.dataSource == null) {
            this.dataSource = resolveDataSource();
        }
    }

    private DataSource resolveDataSource() {
        String[] candidates = {
            "java:comp/env/jdbc/boutique",
            "java:comp/env/mon-app/jdbc/boutique",
            "openejb:Resource/mon-app/jdbc/boutique",
            "openejb:Resource/jdbc/boutique",
            "jdbc/boutique"
        };
        try {
            InitialContext ctx = new InitialContext();
            for (String name : candidates) {
                try {
                    Object obj = ctx.lookup(name);
                    if (obj instanceof DataSource ds) {
                        return ds;
                    }
                } catch (NamingException ignored) {
                }
            }
        } catch (NamingException e) {
            throw new IllegalStateException("Erreur InitialContext pour jdbc/boutique", e);
        }
        throw new IllegalStateException("DataSource jdbc/boutique introuvable dans JNDI");
    }

    private Connection getConnection() throws SQLException {
        if (this.dataSource == null) {
            this.dataSource = resolveDataSource();
        }
        return this.dataSource.getConnection();
    }

    @Override
    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }

        String selectSql = "SELECT prix, stock FROM produit WHERE id = ?";
        String updateSql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        String insertSql = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

        try (Connection conn = getConnection()) {
            BigDecimal prixUnitaire;
            int stockActuel;

            try (PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
                psSelect.setLong(1, produitId);
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (!rs.next()) {
                        throw new DonneesException("Produit introuvable id=" + produitId);
                    }
                    prixUnitaire = rs.getBigDecimal("prix");
                    stockActuel = rs.getInt("stock");
                }
            }

            if (stockActuel < quantite) {
                throw new StockInsuffisantException("Stock insuffisant pour ce produit.");
            }

            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psUpdate.setInt(1, quantite);
                psUpdate.setLong(2, produitId);
                psUpdate.setInt(3, quantite);
                int updated = psUpdate.executeUpdate();
                if (updated == 0) {
                    throw new StockInsuffisantException("Stock insuffisant pour ce produit.");
                }
            }

            try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                psInsert.setLong(1, produitId);
                psInsert.setInt(2, quantite);
                psInsert.setBigDecimal(3, prixUnitaire);
                psInsert.executeUpdate();
            }
        } catch (IllegalArgumentException | DonneesException | StockInsuffisantException e) {
            throw e;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'enregistrement de la vente", e);
        }
    }
}