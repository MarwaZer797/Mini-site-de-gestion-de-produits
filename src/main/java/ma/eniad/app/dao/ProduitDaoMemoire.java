package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import ma.app.model.Produit;

public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
        creer(new Produit(null, "Clavier", "Clavier mécanique", new BigDecimal("249.00"), 12));
        creer(new Produit(null, "Écran", "Écran 24 pouces", new BigDecimal("1490.00"), 0));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, "nom");
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String filtre = (motCle == null) ? "" : motCle.trim().toLowerCase();

        List<Produit> resultat = new ArrayList<>();
        for (Produit p : produits.values()) {
            boolean correspond = filtre.isEmpty()
                    || (p.getNom() != null && p.getNom().toLowerCase().contains(filtre));
            if (correspond) {
                resultat.add(p);
            }
        }

        Comparator<Produit> comparator = getComparator(tri);
        resultat.sort(comparator);
        return resultat;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        long id = sequence.incrementAndGet();
        produit.setId(id);
        produits.put(id, produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        if (produit.getId() != null && produits.containsKey(produit.getId())) {
            produits.put(produit.getId(), produit);
        }
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }

    private Comparator<Produit> getComparator(String tri) {
        if (tri == null) {
            return Comparator.comparing(Produit::getNom, Comparator.nullsLast(String::compareToIgnoreCase));
        }
        return switch (tri) {
            case "prix" -> Comparator.comparing(Produit::getPrix, Comparator.nullsLast(BigDecimal::compareTo));
            case "prix_desc" -> Comparator.comparing(Produit::getPrix, Comparator.nullsLast(BigDecimal::compareTo)).reversed();
            case "stock" -> Comparator.comparingInt(Produit::getStock);
            case "nom" -> Comparator.comparing(Produit::getNom, Comparator.nullsLast(String::compareToIgnoreCase));
            default -> Comparator.comparing(Produit::getNom, Comparator.nullsLast(String::compareToIgnoreCase));
        };
    }
}

