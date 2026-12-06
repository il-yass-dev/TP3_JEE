
package listener;

import dao.ProduitDao;
import dao.ProduitDaoJdbc;
import dao.FabriqueConnexion;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
    	   System.out.println(">>> APPINITLISTENER EST EXECUTE <<<");
        try {
          
            FabriqueConnexion.getConnexion().close();
            ProduitDao produitDao = new ProduitDaoJdbc();

            sce.getServletContext().setAttribute(
                "produitDao", produitDao
            );

            System.out.println("DAO JDBC initialise !");
            System.out.println("Application initialisee !");

        } catch (Exception e) {
            System.out.println("ERREUR DE CONNEXION POSTGRESQL !");
            e.printStackTrace();
        }
    }
}
