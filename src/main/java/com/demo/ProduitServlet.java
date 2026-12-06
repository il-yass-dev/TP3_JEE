package com.demo;
import dao.ProduitDao;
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
import model.Produit;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDao dao;     


@Override
public void init() throws ServletException {
    dao = (ProduitDao) getServletContext().getAttribute("produitDao");

    if (dao == null) {
        throw new ServletException(
            "ProduitDao est null : vérifie l'initialisation dans AppInitListener"
        );
    }
}

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("new".equals(action)) {
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);

        } else if ("edit".equals(action)) {
            Long id = lireId(req.getParameter("id"));
            Optional<Produit> p = (id == null) ? Optional.empty() : dao.trouverParId(id);
            if (p.isEmpty()) {
                resp.sendError(404);
                return;
            }
            req.setAttribute("produit", p.get());
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);

        } else {
            String q = req.getParameter("q");
            String tri = req.getParameter("tri");       // peut être null
            req.setAttribute("produits", dao.rechercher(q, tri));
            req.setAttribute("q", q);
            req.setAttribute("tri", tri);
            req.getRequestDispatcher("/WEB-INF/views/produits/list.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");


        if ("delete".equals(req.getParameter("action"))) {
            Long id = lireId(req.getParameter("id"));
            if (id == null) {
                resp.sendError(404);
                return;
            }
            dao.supprimer(id);
            req.getSession().setAttribute("flash", "Produit supprimé");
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
            erreurs.put("nom", "Le nom est obligatoire (2 à 50 caractères)");
        }
        if (description != null && description.length() > 255) {
            erreurs.put("description", "255 caractères maximum");
        }

        BigDecimal prix = null;
        try {
            prix = new BigDecimal(prixStr == null ? "" : prixStr.trim().replace(',', '.'));
            if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                erreurs.put("prix", "Le prix doit être positif");
            }
        } catch (NumberFormatException e) {
            erreurs.put("prix", "Prix invalide");
        }

        int stock = 0;
        if (stockStr != null && !stockStr.isBlank()) {
            try {
                stock = Integer.parseInt(stockStr.trim());
                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être >= 0");
                }
            } catch (NumberFormatException e) {
                erreurs.put("stock", "Stock invalide");
            }
        }

        Produit p = new Produit();
        p.setId(lireId(idStr));
        p.setNom(nom);
        p.setDescription(description);
        p.setPrix(prix);
        p.setStock(stock);

        if (!erreurs.isEmpty()) {                       
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", p);
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            return;
        }

        if (p.getId() == null) {
            dao.creer(p);
            req.getSession().setAttribute("flash", "Produit créé");
        } else {
            dao.modifier(p);
            req.getSession().setAttribute("flash", "Produit modifié");
        }
        resp.sendRedirect(req.getContextPath() + "/produits");  
    }

   
    private Long lireId(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}