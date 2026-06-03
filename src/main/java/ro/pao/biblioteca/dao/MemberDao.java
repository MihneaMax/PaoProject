package ro.pao.biblioteca.dao;

import ro.pao.biblioteca.db.DatabaseManager;
import ro.pao.biblioteca.enums.MemberType;
import ro.pao.biblioteca.model.Librarian;
import ro.pao.biblioteca.model.Member;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDao {
    public int insert(Member member) throws SQLException {
        String sql = "INSERT INTO members(name, email, member_type, max_loans, department) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getMemberType().name());
            ps.setInt(4, member.getMaxLoans());
            String dept = member instanceof Librarian lib ? lib.getDepartment() : null;
            ps.setString(5, dept);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Nu s-a generat ID pentru membru.");
    }

    public Member findById(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return map(rs);
                }
            }
        }
        return null;
    }

    public List<Member> findAll() throws SQLException {
        List<Member> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM members ORDER BY name")) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public boolean update(Member member) throws SQLException {
        String sql = "UPDATE members SET name=?, email=?, member_type=?, max_loans=?, department=? WHERE id=?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getMemberType().name());
            ps.setInt(4, member.getMaxLoans());
            String dept = member instanceof Librarian lib ? lib.getDepartment() : null;
            ps.setString(5, dept);
            ps.setInt(6, member.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM members WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Member map(ResultSet rs) throws SQLException {
        MemberType type = MemberType.valueOf(rs.getString("member_type"));
        if (type == MemberType.LIBRARIAN) {
            return new Librarian(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("department")
            );
        }
        return new Member(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("email"),
                type,
                rs.getInt("max_loans")
        );
    }
}
