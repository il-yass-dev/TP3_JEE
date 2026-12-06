package dao;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class FabriqueConnexion {

	public static Connection getConnexion() {
	    System.out.println(">>> NOUVELLE VERSION FABRIQUE CONNEXION <<<");

	    try {
	        Class.forName("org.postgresql.Driver");

	        System.out.println(">>> PILOTE POSTGRESQL CHARGE !");

	        Properties props = new Properties();

	        InputStream input =
	            FabriqueConnexion.class.getResourceAsStream("/db.properties");

	        if (input == null) {
	            throw new RuntimeException("db.properties introuvable");
	        }

	        props.load(input);
	        input.close();

	        String url = props.getProperty("db.url");
	        String utilisateur = props.getProperty("db.utilisateur");
	        String motDePasse = props.getProperty("db.motDePasse");

	        return DriverManager.getConnection(
	            url, utilisateur, motDePasse
	        );

	    } catch (Exception e) {
	        e.printStackTrace();
	        throw new DonneesException(
	            "Impossible de se connecter à PostgreSQL", e
	        );
	    }
	}
}