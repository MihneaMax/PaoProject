package ro.pao.biblioteca.dao;

import ro.pao.biblioteca.db.DatabaseManager;
import ro.pao.biblioteca.model.Review;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReviewDao {
    public int insert(Review review) throws SQLException {
        String sql = "INSERT INTO reviews(book_id, member_id, rating, comment, review_date) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, review.getBookId());
            ps.setInt(2, review.getMemberId());
            ps.setInt(3, review.getRating());
            ps.setString(4, review.getComment());
            ps.setDate(5, Date.valueOf(review.getReviewDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Nu s-a generat ID pentru recenzie.");
    }

    public List<Review> findByBook(int bookId) throws SQLException {
        List<Review> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM reviews WHERE book_id = ? ORDER BY review_date DESC")) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public double averageRatingForBook(int bookId) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT AVG(rating) AS avg_rating FROM reviews WHERE book_id = ?")) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("avg_rating");
                }
            }
        }
        return 0;
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM reviews WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Review map(ResultSet rs) throws SQLException {
        return new Review(
                rs.getInt("id"),
                rs.getInt("book_id"),
                rs.getInt("member_id"),
                rs.getInt("rating"),
                rs.getString("comment"),
                rs.getDate("review_date").toLocalDate()
        );
    }
}
