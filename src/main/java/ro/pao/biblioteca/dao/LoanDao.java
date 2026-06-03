package ro.pao.biblioteca.dao;

import ro.pao.biblioteca.db.DatabaseManager;
import ro.pao.biblioteca.enums.LoanStatus;
import ro.pao.biblioteca.model.Loan;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LoanDao {
    public int insert(Loan loan) throws SQLException {
        String sql = "INSERT INTO loans(member_id, book_id, loan_date, due_date, return_date, status) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getMemberId());
            ps.setInt(2, loan.getBookId());
            ps.setDate(3, Date.valueOf(loan.getLoanDate()));
            ps.setDate(4, Date.valueOf(loan.getDueDate()));
            if (loan.getReturnDate() != null) {
                ps.setDate(5, Date.valueOf(loan.getReturnDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, loan.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Nu s-a generat ID pentru imprumut.");
    }

    public Loan findById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM loans WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public List<Loan> findActive() throws SQLException {
        List<Loan> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             ResultSet rs = conn.createStatement().executeQuery(
                     "SELECT * FROM loans WHERE status = 'ACTIVE' OR status = 'OVERDUE' ORDER BY due_date")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public int countActiveByMember(int memberId) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT COUNT(*) AS c FROM loans WHERE member_id = ? AND status IN ('ACTIVE','OVERDUE')")) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("c");
            }
        }
    }

    public boolean update(Loan loan) throws SQLException {
        String sql = "UPDATE loans SET member_id=?, book_id=?, loan_date=?, due_date=?, return_date=?, status=? WHERE id=?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, loan.getMemberId());
            ps.setInt(2, loan.getBookId());
            ps.setDate(3, Date.valueOf(loan.getLoanDate()));
            ps.setDate(4, Date.valueOf(loan.getDueDate()));
            if (loan.getReturnDate() != null) {
                ps.setDate(5, Date.valueOf(loan.getReturnDate()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, loan.getStatus().name());
            ps.setInt(7, loan.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM loans WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Loan map(ResultSet rs) throws SQLException {
        Date ret = rs.getDate("return_date");
        return new Loan(
                rs.getInt("id"),
                rs.getInt("member_id"),
                rs.getInt("book_id"),
                rs.getDate("loan_date").toLocalDate(),
                rs.getDate("due_date").toLocalDate(),
                ret != null ? ret.toLocalDate() : null,
                LoanStatus.valueOf(rs.getString("status"))
        );
    }
}
