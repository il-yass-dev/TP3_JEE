package test;

import dao.ProduitDao;
import dao.ProduitDaoMemorie;
import model.Produit;

public class TestDao {

    public static void main(String[] args) {
        ProduitDao dao = new ProduitDaoMemorie();

        System.out.println("1. Tous : " + dao.trouverTous().size() + " (attendu : 2)");
        System.out.println("2. Recherche 'lap' : " + dao.rechercher("lap", null).size() + " (attendu : 1)");
        System.out.println("3. Tri prix_desc, premier : "
                + dao.rechercher(null, "prix_desc").get(0).getNom() + " (attendu : Laptop)");
        System.out.println("4. Tri prix, premier : "
                + dao.rechercher(null, "prix").get(0).getNom() + " (attendu : Souris)");
        System.out.println("5. Tri stock, premier : "
                + dao.rechercher(null, "stock").get(0).getNom() + " (attendu : Laptop)");
        System.out.println("6. Tri inconnu : "
                + dao.rechercher(null, "abc").get(0).getNom() + " (attendu : Laptop, tri par nom)");

        System.out.println("7. Id 1 existe : " + dao.trouverParId(1).isPresent() + " (attendu : true)");
        System.out.println("8. Id 99 existe : " + dao.trouverParId(99).isPresent() + " (attendu : false)");
    }
}