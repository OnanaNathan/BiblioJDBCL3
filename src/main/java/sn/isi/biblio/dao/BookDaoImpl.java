
package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {
    // Transformer une ligne SQL en objet Book
    private Book mapRow(ResultSet rs) throws SQLException {

        Book book = new Book();

        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setPublicationYear(rs.getInt("publication_year"));
        book.setPublisher(rs.getString("publisher"));
        book.setPageCount(rs.getInt("page_count"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setCategoryId(rs.getInt("category_id"));
        book.setAuthorId(rs.getInt("author_id"));

        return book;
    }
    // Ajouter un livre
    @Override
    public Book save(Book book) {

        String sql = """
                INSERT INTO book (
                    isbn, title, publication_year, publisher,
                    page_count, total_copies, available_copies,
                    category_id, author_id
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setInt(3, book.getPublicationYear());
            ps.setString(4, book.getPublisher());
            ps.setInt(5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());

            // Au départ, tous les exemplaires sont disponibles
            ps.setInt(7, book.getTotalCopies());

            ps.setInt(8, book.getCategoryId());
            ps.setInt(9, book.getAuthorId());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    book.setId(rs.getInt(1));
                }
            }

            book.setAvailableCopies(book.getTotalCopies());

            return book;

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout du livre", e);
        }
    }
    // Rechercher un livre par son identifiant
    @Override
    public Optional<Book> findById(Integer id) {

        String sql = "SELECT * FROM book WHERE id = ?";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de la recherche du livre", e);
        }
    }
}
