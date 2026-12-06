
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import model.Produit;

public class ProduitDaoJdbc implements ProduitDao {

    @Override
    public List<Produit> trouverTous() {
        List<Produit> produits = new ArrayList<>();

        String sql = "SELECT * FROM produit ORDER BY id";

        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produits.add(lireProduit(rs));
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur lecture des produits", e);
        }

        return produits;
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        List<Produit> produits = new ArrayList<>();

        String ordre = ordreSql(tri);

        String sql = "SELECT * FROM produit "
                   + "WHERE nom ILIKE ? "
                   + "ORDER BY " + ordre;

        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + (motCle == null ? "" : motCle) + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(lireProduit(rs));
                }
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur recherche des produits", e);
        }

        return produits;
    }

    private String ordreSql(String tri) {
        if ("prix".equals(tri)) return "prix ASC";
        if ("prix_desc".equals(tri)) return "prix DESC";
        if ("nom".equals(tri)) return "nom ASC";
        return "id ASC";
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT * FROM produit WHERE id = ?";

        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(lireProduit(rs));
                }
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur recherche produit " + id, e);
        }

        return Optional.empty();
    }

    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) "
                   + "VALUES (?, ?, ?, ?) RETURNING id";

        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    produit.setId(rs.getLong("id"));
                }
            }

            return produit;

        } catch (SQLException e) {
            throw new DonneesException("Erreur création produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        String sql = "UPDATE produit SET nom=?, description=?, prix=?, stock=? "
                   + "WHERE id=?";

        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DonneesException("Erreur modification produit", e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id=?";

        try (Connection conn = FabriqueConnexion.getConnexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                throw new ContrainteException(
                    "Impossible de supprimer un produit déjà vendu");
            }

            throw new DonneesException("Erreur suppression produit", e);
        }
    }

    private Produit lireProduit(ResultSet rs) throws SQLException {
        Produit p = new Produit(
            rs.getString("nom"),
            rs.getString("description"),
            rs.getBigDecimal("prix").toString(),
            rs.getInt("stock")
        );

        p.setId(rs.getLong("id"));
        return p;
    }

      

    
}
