package ma.app.web;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import ma.eniad.app.dao.DonneesException;
import ma.eniad.app.dao.StockInsuffisantException;
import ma.eniad.app.service.BoutiqueService;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    @Inject
    private BoutiqueService boutiqueService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            long produitId = Long.parseLong(req.getParameter("produitId"));
            int quantite = Integer.parseInt(req.getParameter("quantite"));

            boutiqueService.effectuerVente(produitId, quantite);

            req.getSession().setAttribute("flash", "Vente enregistrée avec succès.");
            resp.sendRedirect(req.getContextPath() + "/produits");
        } catch (Exception e) {
            StockInsuffisantException stockEx = extraireCause(e, StockInsuffisantException.class);
            IllegalArgumentException argEx = extraireCause(e, IllegalArgumentException.class);
            DonneesException dbEx = extraireCause(e, DonneesException.class);

            if (stockEx != null) {
                req.getSession().setAttribute("flash", stockEx.getMessage());
                resp.sendRedirect(req.getContextPath() + "/produits");
            } else if (argEx != null || e instanceof NumberFormatException) {
                req.getSession().setAttribute("flash", argEx != null ? argEx.getMessage() : "Quantité ou identifiant invalide.");
                resp.sendRedirect(req.getContextPath() + "/produits");
            } else if (dbEx != null) {
                req.setAttribute("erreur", dbEx.getMessage());
                req.getRequestDispatcher("/erreur-bd.jsp").forward(req, resp);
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