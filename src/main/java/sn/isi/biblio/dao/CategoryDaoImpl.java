
package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;

import java.util.List;
import java.util.ArrayList;

import java.util.Map;
import java.util.LinkedHashMap;

import java.sql.*;
import java.util.Optional;

public class CategoryDaoImpl implements CategoryDao {

    // Transformer une ligne SQL en objet Category
    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("id"),
                rs.getString("label")
        );
    }

    // Ajouter une catégorie
    @Override
    public Category save(Category category) {
        String sql = "INSERT INTO category (label) VALUES (?)";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, category.getLabel());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    category.setId(rs.getInt(1));
                }
            }

            return category;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout de la catégorie", e);
        }
    }

    // Rechercher une catégorie par son identifiant
    @Override
    public Optional<Category> findById(Integer id) {
        String sql = "SELECT * FROM category WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche de la catégorie", e);
        }
    }

    // Récupérer toutes les catégories
    @Override
    public java.util.List<Category> findAll() {
        String sql = "SELECT * FROM category ORDER BY id";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            java.util.List<Category> categories = new java.util.ArrayList<>();

            while (rs.next()) {
                categories.add(mapRow(rs));
            }

            return categories;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la liste des catégories", e);
        }
    }

    // Modifier une catégorie
    @Override
    public boolean update(Category category) {
        String sql = "UPDATE category SET label = ? WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, category.getLabel());
            ps.setInt(2, category.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la modification", e);
        }
    }

    // Supprimer une catégorie
    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM category WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la suppression", e);
        }
    }

    // Récupérer les catégories avec le nombre de livres
    @Override
    public Map<Category, Integer> findAllWithBookCount() {

        String sql = """
                SELECT c.id, c.label, COUNT(b.id) AS book_count
                FROM category c
                LEFT JOIN book b ON c.id = b.category_id
                GROUP BY c.id, c.label
                ORDER BY c.id
                """;

        Map<Category, Integer> result = new LinkedHashMap<>();

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Category category = mapRow(rs);
                int count = rs.getInt("book_count");

                result.put(category, count);
            }

            return result;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors du comptage des livres par catégorie", e);
        }
    }
}
