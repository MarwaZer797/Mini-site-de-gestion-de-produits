package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }

        String selectSql = "SELECT prix, stock FROM produit WHERE id = ?";
        String updateSql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        String insertSql = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

        try (Connection conn = FabriqueConnexion.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal prixUnitaire;
                int stockActuel;

                try (PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
                    psSelect.setLong(1, produitId);
                    try (ResultSet rs = psSelect.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            throw new DonneesException("Produit introuvable id=" + produitId);
                        }
                        prixUnitaire = rs.getBigDecimal("prix");
                        stockActuel = rs.getInt("stock");
                    }
                }

                if (stockActuel < quantite) {
                    conn.rollback();
                    throw new StockInsuffisantException("Stock insuffisant pour ce produit.");
                }

                try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                    psUpdate.setInt(1, quantite);
                    psUpdate.setLong(2, produitId);
                    psUpdate.setInt(3, quantite);
                    int updated = psUpdate.executeUpdate();
                    if (updated == 0) {
                        conn.rollback();
                        throw new StockInsuffisantException("Stock insuffisant pour ce produit.");
                    }
                }

                try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                    psInsert.setLong(1, produitId);
                    psInsert.setInt(2, quantite);
                    psInsert.setBigDecimal(3, prixUnitaire);
                    psInsert.executeUpdate();
                }

                conn.commit();
            } catch (StockInsuffisantException e) {
                throw e;
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                throw new DonneesException("Erreur lors de l'enregistrement de la vente", e);
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur de connexion lors de la vente", e);
        }
    }
}