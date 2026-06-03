package ro.pao.biblioteca.service;

import ro.pao.biblioteca.dao.AuthorDao;
import ro.pao.biblioteca.exception.NotFoundException;
import ro.pao.biblioteca.model.Author;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class AuthorService {
    private final AuthorDao authorDao = new AuthorDao();
    private final AuditService audit = AuditService.getInstance();

    public int addAuthor(Author author) throws SQLException {
        int id = authorDao.insert(author);
        author.setId(id);
        audit.log("adauga_autor");
        return id;
    }

    public Author getAuthor(int id) throws SQLException, NotFoundException {
        Author author = authorDao.findById(id);
        if (author == null) {
            throw new NotFoundException("Autorul cu id " + id + " nu exista.");
        }
        audit.log("citeste_autor");
        return author;
    }

    public List<Author> listAuthors() throws SQLException {
        audit.log("listeaza_autori");
        return authorDao.findAll();
    }

    public void updateAuthor(Author author) throws SQLException, NotFoundException {
        if (authorDao.findById(author.getId()) == null) {
            throw new NotFoundException("Autorul cu id " + author.getId() + " nu exista.");
        }
        authorDao.update(author);
        audit.log("actualizeaza_autor");
    }

    public void deleteAuthor(int id) throws SQLException, NotFoundException {
        if (!authorDao.delete(id)) {
            throw new NotFoundException("Autorul cu id " + id + " nu exista.");
        }
        audit.log("sterge_autor");
    }

    /** TreeSet sortat dupa nume (Comparable pe Author). */
    public TreeSet<Author> getAuthorsSorted() throws SQLException {
        TreeSet<Author> sorted = new TreeSet<>(authorDao.findAll());
        audit.log("raport_autori_sortati");
        return sorted;
    }

    /** TreeMap: autor -> numar carti. */
    public TreeMap<String, Integer> topAuthorsByBookCount() throws SQLException {
        TreeMap<String, Integer> report = new TreeMap<>();
        for (Author author : authorDao.findAll()) {
            int count = authorDao.countBooksByAuthor(author.getId());
            if (count > 0) {
                report.put(author.getName(), count);
            }
        }
        audit.log("raport_top_autori");
        return report;
    }

    public List<String> reportTopAuthorsFormatted() throws SQLException {
        return topAuthorsByBookCount().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .map(e -> e.getKey() + ": " + e.getValue() + " carti")
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
