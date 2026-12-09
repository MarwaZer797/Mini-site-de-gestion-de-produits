package ma.eniad.app.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import java.util.List;
import java.util.Optional;
import ma.app.model.Produit;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;

@Stateless
public class BoutiqueService {

    @EJB
    private ProduitDao produitDao;

    @EJB
    private VenteDao venteDao;

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Produit> listerProduits(String motCle, String tri) {
        return produitDao.rechercher(motCle, tri);
    }

    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Optional<Produit> trouverProduit(long id) {
        return produitDao.trouverParId(id);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Produit creerProduit(Produit produit) {
        return produitDao.creer(produit);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void modifierProduit(Produit produit) {
        produitDao.modifier(produit);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void supprimerProduit(long id) {
        produitDao.supprimer(id);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void effectuerVente(long produitId, int quantite) {
        venteDao.vendre(produitId, quantite);
    }
}