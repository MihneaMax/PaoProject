package ro.pao.biblioteca.dao;

import ro.pao.biblioteca.db.DatabaseManager;
import ro.pao.biblioteca.model.Author;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuthorDao {
    public int insert(Author author) throws SQLException {
        String sql = "INSERT INTO authors(name, email, nationality, birth_year) VALUES (?,?,?,?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, author.getName());
            ps.setString(2, author.getEmail());
            ps.setString(3, author.getNationality());
            ps.setInt(4, author.getBirthYear());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Nu s-a generat ID pentru autor.");
    }

    public Author findById(int id) throws SQLException {
        String sql = "SELECT * FROM authors WHERE id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public List<Author> findAll() throws SQLException {
        List<Author> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM authors ORDER BY name")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public boolean update(Author author) throws SQLException {
        String sql = "UPDATE authors SET name=?, email=?, nationality=?, birth_year=? WHERE id=?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, author.getName());
            ps.setString(2, author.getEmail());
            ps.setString(3, author.getNationality());
            ps.setInt(4, author.getBirthYear());
            ps.setInt(5, author.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM authors WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countBooksByAuthor(int authorId) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) AS c FROM books WHERE author_id = ?")) {
            ps.setInt(1, authorId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("c");
            }
        }
    }

    private Author map(ResultSet rs) throws SQLException {
        return new Author(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("nationality"),
                rs.getInt("birth_year")
        );
    }
}
