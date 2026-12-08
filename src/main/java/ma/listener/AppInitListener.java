package ma.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.ProduitDaoJdbc;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ProduitDao produitDao = new ProduitDaoJdbc();
        sce.getServletContext().setAttribute("produitDao", produitDao);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}