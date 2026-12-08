package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.eniad.app.dao.DonneesException;
import ma.eniad.app.dao.StockInsuffisantException;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.dao.VenteDaoJdbc;

import java.io.IOException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;

    @Override
    public void init() {
        Object attr = getServletContext().getAttribute("venteDao");
        this.venteDao = (attr instanceof VenteDao dao) ? dao : new VenteDaoJdbc();
    }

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

            venteDao.vendre(produitId, quantite);

            req.getSession().setAttribute("flash", "Vente enregistrée avec succès.");
            resp.sendRedirect(req.getContextPath() + "/produits");
        } catch (IllegalArgumentException | StockInsuffisantException e) {
            req.getSession().setAttribute("flash", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/produits");
        } catch (DonneesException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/erreur-bd.jsp").forward(req, resp);
        }
    }
}