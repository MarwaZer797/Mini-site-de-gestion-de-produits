package ma.eniad.app.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import ma.eniad.app.dao.DonneesException;

@Stateless
public class AuditService {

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

    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void journaliser(String message) {
        String sql = "INSERT INTO audit (message) VALUES (?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, message);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'enregistrement dans la table audit", e);
        }
    }
}