package ma.eniad.app.dao;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import ma.app.model.Produit;

@Stateless
public class ProduitDaoJdbc implements ProduitDao {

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
    public List<Produit> trouverTous() {
        return rechercher(null, "nom");
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String orderBy = resolveOrderBy(tri);
        String filtre = (motCle == null) ? "" : motCle.trim();
        boolean avecFiltre = !filtre.isEmpty();

        String sql = avecFiltre
                ? "SELECT id, nom, description, prix, stock FROM produit WHERE nom LIKE ? ORDER BY " + orderBy
                : "SELECT id, nom, description, prix, stock FROM produit ORDER BY " + orderBy;

        List<Produit> liste = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (avecFiltre) {
                ps.setString(1, "%" + filtre + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperProduit(rs));
                }
            }
            return liste;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche des produits", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT id, nom, description, prix, stock FROM produit WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapperProduit(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la lecture du produit id=" + id, e);
        }
    }

    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    produit.setId(keys.getLong(1));
                }
            }
            return produit;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la création du produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit id=" + produit.getId(), e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()) || e.getErrorCode() == 1451) {
                throw new ContrainteException("Impossible de supprimer ce produit car il est lié à des ventes.", e);
            }
            throw new DonneesException("Erreur lors de la suppression du produit id=" + id, e);
        }
    }

    private String resolveOrderBy(String tri) {
        if (tri == null) {
            return "nom ASC";
        }
        return switch (tri) {
            case "prix" -> "prix ASC";
            case "prix_desc" -> "prix DESC";
            case "stock" -> "stock ASC";
            case "nom" -> "nom ASC";
            default -> "nom ASC";
        };
    }

    private Produit mapperProduit(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String nom = rs.getString("nom");
        String description = rs.getString("description");
        BigDecimal prix = rs.getBigDecimal("prix");
        int stock = rs.getInt("stock");
        return new Produit(id, nom, description, prix, stock);
    }
}