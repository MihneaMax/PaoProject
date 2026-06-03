package ro.pao.biblioteca.service;

import ro.pao.biblioteca.dao.AuthorDao;
import ro.pao.biblioteca.dao.BookDao;
import ro.pao.biblioteca.dao.CategoryDao;
import ro.pao.biblioteca.enums.ItemFormat;
import ro.pao.biblioteca.exception.NotFoundException;
import ro.pao.biblioteca.model.EBook;
import ro.pao.biblioteca.model.LibraryItem;
import ro.pao.biblioteca.model.PhysicalBook;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookService {
    private final BookDao bookDao = new BookDao();
    private final AuthorDao authorDao = new AuthorDao();
    private final CategoryDao categoryDao = new CategoryDao();
    private final AuditService audit = AuditService.getInstance();

    public int addPhysicalBook(PhysicalBook book) throws SQLException, NotFoundException {
        validateReferences(book);
        int id = bookDao.insert(book);
        book.setId(id);
        audit.log("adauga_carte_fizica");
        return id;
    }

    public int addEBook(EBook book) throws SQLException, NotFoundException {
        validateReferences(book);
        int id = bookDao.insert(book);
        book.setId(id);
        audit.log("adauga_ebook");
        return id;
    }

    public LibraryItem getBook(int id) throws SQLException, NotFoundException {
        LibraryItem item = bookDao.findById(id);
        if (item == null) {
            throw new NotFoundException("Cartea cu id " + id + " nu exista.");
        }
        audit.log("citeste_carte");
        return item;
    }

    public List<LibraryItem> listBooks() throws SQLException {
        audit.log("listeaza_carti");
        return bookDao.findAll();
    }

    public List<LibraryItem> searchByTitle(String keyword) throws SQLException {
        audit.log("cauta_carte_titlu");
        return bookDao.findByTitleContains(keyword);
    }

    public List<LibraryItem> filterByCategory(int categoryId) throws SQLException, NotFoundException {
        if (categoryDao.findById(categoryId) == null) {
            throw new NotFoundException("Categoria cu id " + categoryId + " nu exista.");
        }
        audit.log("filtreaza_carti_categorie");
        return bookDao.findByCategory(categoryId);
    }

    public void updateBook(LibraryItem item) throws SQLException, NotFoundException {
        if (bookDao.findById(item.getId()) == null) {
            throw new NotFoundException("Cartea cu id " + item.getId() + " nu exista.");
        }
        validateReferences(item);
        bookDao.update(item);
        audit.log("actualizeaza_carte");
    }

    public void deleteBook(int id) throws SQLException, NotFoundException {
        if (!bookDao.delete(id)) {
            throw new NotFoundException("Cartea cu id " + id + " nu exista.");
        }
        audit.log("sterge_carte");
    }

    /** HashSet cu titlurile cartilor disponibile. */
    public Set<String> availableBookTitles() throws SQLException {
        HashSet<String> titles = new HashSet<>();
        for (LibraryItem item : bookDao.findAll()) {
            if (item.isAvailable()) {
                titles.add(item.getTitle());
            }
        }
        audit.log("raport_carti_disponibile");
        return titles;
    }

    public List<LibraryItem> listByFormat(ItemFormat format) throws SQLException {
        List<LibraryItem> filtered = new ArrayList<>();
        for (LibraryItem item : bookDao.findAll()) {
            if (item.getFormat() == format) {
                filtered.add(item);
            }
        }
        audit.log("filtreaza_carti_format");
        return filtered;
    }

    private void validateReferences(LibraryItem item) throws SQLException, NotFoundException {
        if (authorDao.findById(item.getAuthorId()) == null) {
            throw new NotFoundException("Autorul cu id " + item.getAuthorId() + " nu exista.");
        }
        if (categoryDao.findById(item.getCategoryId()) == null) {
            throw new NotFoundException("Categoria cu id " + item.getCategoryId() + " nu exista.");
        }
    }
}
