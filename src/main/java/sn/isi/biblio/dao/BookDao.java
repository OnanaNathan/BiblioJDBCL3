
package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;
import java.util.List;

public interface BookDao extends GenericDao<Book, Integer> {

    List<Book> findByTitle(String keyword);

    List<Book> findByIsbn(String isbn);

    List<Book> findByAuthor(String authorName);

    List<Book> findByCategory(String categoryName);

}
