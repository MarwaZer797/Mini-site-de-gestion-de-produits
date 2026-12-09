package ma.app.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Panier implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<Long, LignePanier> lignes = new LinkedHashMap<>();

    public void ajouter(Produit produit, int quantite) {
        if (produit == null || produit.getId() == null) {
            throw new IllegalArgumentException("Produit invalide.");
        }
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être strictement positive.");
        }
        LignePanier existante = lignes.get(produit.getId());
        if (existante == null) {
            lignes.put(produit.getId(), new LignePanier(produit, quantite));
        } else {
            existante.setProduit(produit);
            existante.setQuantite(existante.getQuantite() + quantite);
        }
    }

    public void retirer(long produitId) {
        lignes.remove(produitId);
    }

    public void vider() {
        lignes.clear();
    }

    public boolean isVide() {
        return lignes.isEmpty();
    }

    public List<LignePanier> getLignes() {
        return new ArrayList<>(lignes.values());
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LignePanier ligne : lignes.values()) {
            total = total.add(ligne.getSousTotal());
        }
        return total;
    }
}