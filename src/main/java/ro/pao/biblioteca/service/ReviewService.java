package ro.pao.biblioteca.service;

import ro.pao.biblioteca.dao.BookDao;
import ro.pao.biblioteca.dao.MemberDao;
import ro.pao.biblioteca.dao.ReviewDao;
import ro.pao.biblioteca.exception.NotFoundException;
import ro.pao.biblioteca.model.Review;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReviewService {
    private final ReviewDao reviewDao = new ReviewDao();
    private final BookDao bookDao = new BookDao();
    private final MemberDao memberDao = new MemberDao();
    private final AuditService audit = AuditService.getInstance();

    public int addReview(int bookId, int memberId, int rating, String comment) throws SQLException, NotFoundException {
        if (bookDao.findById(bookId) == null) {
            throw new NotFoundException("Cartea cu id " + bookId + " nu exista.");
        }
        if (memberDao.findById(memberId) == null) {
            throw new NotFoundException("Membrul cu id " + memberId + " nu exista.");
        }
        Review review = new Review(0, bookId, memberId, rating, comment, LocalDate.now());
        int id = reviewDao.insert(review);
        audit.log("adauga_recenzie");
        return id;
    }

    public List<Review> getReviewsForBook(int bookId) throws SQLException, NotFoundException {
        if (bookDao.findById(bookId) == null) {
            throw new NotFoundException("Cartea cu id " + bookId + " nu exista.");
        }
        audit.log("listeaza_recenzii_carte");
        return reviewDao.findByBook(bookId);
    }

    public double averageRating(int bookId) throws SQLException, NotFoundException {
        if (bookDao.findById(bookId) == null) {
            throw new NotFoundException("Cartea cu id " + bookId + " nu exista.");
        }
        audit.log("rating_mediu_carte");
        return reviewDao.averageRatingForBook(bookId);
    }
}
