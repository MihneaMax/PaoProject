package ro.pao.biblioteca.dao;

import ro.pao.biblioteca.db.DatabaseManager;
import ro.pao.biblioteca.enums.ItemFormat;
import ro.pao.biblioteca.model.EBook;
import ro.pao.biblioteca.model.LibraryItem;
import ro.pao.biblioteca.model.PhysicalBook;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDao {
    public int insert(LibraryItem item) throws SQLException {
        String sql = """
            INSERT INTO books(title, author_id, category_id, publisher_id, publication_year, format,
                available, isbn, pages, shelf_location, file_format, file_size_mb, drm_protected)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(ps, item);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Nu s-a generat ID pentru carte.");
    }

    public LibraryItem findById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM books WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public List<LibraryItem> findAll() throws SQLException {
        List<LibraryItem> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM books ORDER BY title")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public List<LibraryItem> findByTitleContains(String keyword) throws SQLException {
        List<LibraryItem> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM books WHERE LOWER(title) LIKE ? ORDER BY title")) {
            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public List<LibraryItem> findByCategory(int categoryId) throws SQLException {
        List<LibraryItem> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM books WHERE category_id = ? ORDER BY title")) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public boolean update(LibraryItem item) throws SQLException {
        String sql = """
            UPDATE books SET title=?, author_id=?, category_id=?, publisher_id=?, publication_year=?,
                format=?, available=?, isbn=?, pages=?, shelf_location=?, file_format=?, file_size_mb=?, drm_protected=?
            WHERE id=?
            """;
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, item);
            ps.setInt(14, item.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM books WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public void setAvailability(int bookId, boolean available) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE books SET available = ? WHERE id = ?")) {
            ps.setBoolean(1, available);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        }
    }

    private void fillStatement(PreparedStatement ps, LibraryItem item) throws SQLException {
        ps.setString(1, item.getTitle());
        ps.setInt(2, item.getAuthorId());
        ps.setInt(3, item.getCategoryId());
        ps.setInt(4, item.getPublisherId());
        ps.setInt(5, item.getPublicationYear());
        ps.setString(6, item.getFormat().name());
        ps.setBoolean(7, item.isAvailable());

        if (item instanceof PhysicalBook pb) {
            ps.setString(8, pb.getIsbn());
            ps.setInt(9, pb.getPages());
            ps.setString(10, pb.getShelfLocation());
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.DOUBLE);
            ps.setNull(13, Types.BOOLEAN);
        } else if (item instanceof EBook eb) {
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.VARCHAR);
            ps.setString(11, eb.getFileFormat());
            ps.setDouble(12, eb.getFileSizeMb());
            ps.setBoolean(13, eb.isDrmProtected());
        } else {
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.DOUBLE);
            ps.setNull(13, Types.BOOLEAN);
        }
    }

    private LibraryItem map(ResultSet rs) throws SQLException {
        ItemFormat format = ItemFormat.valueOf(rs.getString("format"));
        if (format == ItemFormat.PHYSICAL) {
            return new PhysicalBook(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getInt("author_id"),
                    rs.getInt("category_id"),
                    rs.getInt("publisher_id"),
                    rs.getInt("publication_year"),
                    rs.getBoolean("available"),
                    rs.getString("isbn"),
                    rs.getInt("pages"),
                    rs.getString("shelf_location")
            );
        }
        return new EBook(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getInt("author_id"),
                rs.getInt("category_id"),
                rs.getInt("publisher_id"),
                rs.getInt("publication_year"),
                rs.getBoolean("available"),
                rs.getString("file_format"),
                rs.getDouble("file_size_mb"),
                rs.getBoolean("drm_protected")
        );
    }
}
