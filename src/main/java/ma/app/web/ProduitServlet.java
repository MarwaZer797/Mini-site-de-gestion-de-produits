package ma.app.web;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import ma.app.model.Produit;
import ma.eniad.app.dao.ContrainteException;
import ma.eniad.app.service.BoutiqueService;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    @Inject
    private BoutiqueService boutiqueService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action == null || action.isEmpty()) {
            String motCle = req.getParameter("q");
            String tri = req.getParameter("tri");
            req.setAttribute("produits", boutiqueService.listerProduits(motCle, tri));
            req.setAttribute("q", motCle);
            req.setAttribute("tri", tri);
            req.getRequestDispatcher("/WEB-INF/views/produits/list.jsp").forward(req, resp);
        } else if ("new".equals(action)) {
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
        } else if ("edit".equals(action)) {
            try {
                long id = Long.parseLong(req.getParameter("id"));
                Optional<Produit> p = boutiqueService.trouverProduit(id);
                if (p.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Produit introuvable");
                    return;
                }
                req.setAttribute("produit", p.get());
                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID invalide");
            }
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            try {
                long id = Long.parseLong(req.getParameter("id"));
                boutiqueService.supprimerProduit(id);
                req.getSession().setAttribute("flash", "Produit supprimé avec succès.");
            } catch (Exception e) {
                ContrainteException contrainte = extraireCause(e, ContrainteException.class);
                if (contrainte != null) {
                    req.getSession().setAttribute("flash", contrainte.getMessage());
                } else if (e instanceof NumberFormatException) {
                    req.getSession().setAttribute("flash", "ID de produit invalide.");
                } else {
                    throw new ServletException(e);
                }
            }
            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        String idStr = req.getParameter("id");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");
        String prixStr = req.getParameter("prix");
        String stockStr = req.getParameter("stock");

        Map<String, String> erreurs = new HashMap<>();

        if (nom == null || nom.trim().length() < 2 || nom.trim().length() > 50) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
        }

        BigDecimal prix = null;
        try {
            prix = new BigDecimal(prixStr);
            if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                erreurs.put("prix", "Le prix doit être strictement positif.");
            }
        } catch (Exception e) {
            erreurs.put("prix", "Prix invalide.");
        }

        int stock = 0;
        try {
            if (stockStr != null && !stockStr.isEmpty()) {
                stock = Integer.parseInt(stockStr);
                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être supérieur ou égal à 0.");
                }
            }
        } catch (NumberFormatException e) {
            erreurs.put("stock", "Stock invalide.");
        }

        if (description != null && description.length() > 255) {
            erreurs.put("description", "La description ne doit pas dépasser 255 caractères.");
        }

        Long id = (idStr != null && !idStr.isEmpty()) ? Long.parseLong(idStr) : null;
        Produit produit = new Produit(id, nom, description, prix, stock);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
        } else {
            if (id == null) {
                boutiqueService.creerProduit(produit);
            } else {
                boutiqueService.modifierProduit(produit);
            }
            req.getSession().setAttribute("flash", "Produit \"" + nom + "\" enregistré avec succès.");
            resp.sendRedirect(req.getContextPath() + "/produits");
        }
    }

    private <T extends Throwable> T extraireCause(Throwable t, Class<T> type) {
        Throwable curr = t;
        while (curr != null) {
            if (type.isInstance(curr)) {
                return type.cast(curr);
            }
            curr = curr.getCause();
        }
        return null;
    }
}