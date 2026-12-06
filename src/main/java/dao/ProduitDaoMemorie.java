package dao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import model.Produit;

public class ProduitDaoMemorie implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        List<Produit> resultat = new ArrayList<>();
        for (Produit p : produits.values()) {
            boolean garder = (motCle == null || motCle.isBlank())
                    || p.getNom().toLowerCase().contains(motCle.trim().toLowerCase());
            if (garder) {
                resultat.add(p);
            }
        }
        resultat.sort(ordrePour(tri));
        return resultat;
    }

 
    private Comparator<Produit> ordrePour(String tri) {
        if ("prix".equals(tri)) {
            return Comparator.comparing(Produit::getPrix);
        } else if ("prix_desc".equals(tri)) {
            return Comparator.comparing(Produit::getPrix).reversed();
        } else if ("stock".equals(tri)) {
            return Comparator.comparingInt(Produit::getStock);
        } else {
            return Comparator.comparing(Produit::getNom, String.CASE_INSENSITIVE_ORDER);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        if (produit.getId() == null || !produits.containsKey(produit.getId())) {
            throw new DonneesException("Produit introuvable : " + produit.getId());
        }
        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}