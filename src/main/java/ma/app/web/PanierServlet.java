package ma.app.web;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;
import ma.app.model.LignePanier;
import ma.app.model.Panier;
import ma.app.model.Produit;
import ma.eniad.app.dao.StockInsuffisantException;
import ma.eniad.app.service.AuditService;
import ma.eniad.app.service.BoutiqueService;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private static final String SESSION_PANIER_KEY = "panier";

    @Inject
    private BoutiqueService boutiqueService;

    @EJB
    private AuditService auditService;

    private Panier getOrCreatePanier(HttpServletRequest req) {
        HttpSession session = req.getSession();
        Panier panier = (Panier) session.getAttribute(SESSION_PANIER_KEY);
        if (panier == null) {
            panier = new Panier();
            session.setAttribute(SESSION_PANIER_KEY, panier);
        }
        return panier;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Panier panier = getOrCreatePanier(req);
        req.setAttribute("lignes", panier.getLignes());
        req.setAttribute("total", panier.getTotal());
        req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        Panier panier = getOrCreatePanier(req);

        try {
            if ("ajouter".equals(action)) {
                long produitId = Long.parseLong(req.getParameter("produitId"));
                int quantite = 1;
                String qteParam = req.getParameter("quantite");
                if (qteParam != null && !qteParam.isBlank()) {
                    quantite = Integer.parseInt(qteParam);
                }
                if (quantite <= 0) {
                    session.setAttribute("flash", "La quantité doit être strictement positive.");
                    resp.sendRedirect(req.getContextPath() + "/produits");
                    return;
                }
                Optional<Produit> opt = boutiqueService.trouverProduit(produitId);
                if (opt.isEmpty()) {
                    session.setAttribute("flash", "Produit introuvable.");
                    resp.sendRedirect(req.getContextPath() + "/produits");
                    return;
                }
                panier.ajouter(opt.get(), quantite);
                session.setAttribute("flash", "Produit ajouté au panier.");
                resp.sendRedirect(req.getContextPath() + "/produits");
                return;
            }

            if ("retirer".equals(action)) {
                long produitId = Long.parseLong(req.getParameter("produitId"));
                panier.retirer(produitId);
                session.setAttribute("flash", "Produit retiré du panier.");
                resp.sendRedirect(req.getContextPath() + "/panier");
                return;
            }

            if ("commander".equals(action)) {
                if (panier.isVide()) {
                    session.setAttribute("flash", "Votre panier est vide.");
                    resp.sendRedirect(req.getContextPath() + "/panier");
                    return;
                }
                BigDecimal totalCommande = panier.getTotal();
                int nbLignes = panier.getLignes().size();

                for (LignePanier ligne : panier.getLignes()) {
                    boutiqueService.effectuerVente(ligne.getProduit().getId(), ligne.getQuantite());
                }

                auditService.journaliser("Commande réussie (lignes=" + nbLignes + ", total=" + totalCommande + " DH)");

                panier.vider();
                session.removeAttribute(SESSION_PANIER_KEY);
                session.setAttribute("flash", "Commande validée avec succès.");
                resp.sendRedirect(req.getContextPath() + "/produits");
                return;
            }

            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue");
        } catch (Exception e) {
            StockInsuffisantException stockEx = extraireCause(e, StockInsuffisantException.class);
            IllegalArgumentException argEx = extraireCause(e, IllegalArgumentException.class);

            if (stockEx != null) {
                auditService.journaliser("Commande refusée (stock insuffisant) : " + stockEx.getMessage());
                session.setAttribute("flash", stockEx.getMessage());
                resp.sendRedirect(req.getContextPath() + "/panier");
            } else if (argEx != null || e instanceof NumberFormatException) {
                String msg = (argEx != null) ? argEx.getMessage() : "Paramètres invalides.";
                auditService.journaliser("Commande refusée (paramètres invalides) : " + msg);
                session.setAttribute("flash", msg);
                resp.sendRedirect(req.getContextPath() + "/panier");
            } else {
                throw new ServletException(e);
            }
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