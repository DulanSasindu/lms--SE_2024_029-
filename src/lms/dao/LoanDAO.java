package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LoanDAO {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public record OpenLoan(String itemId, String memberId, String borrowedAt) {
    }

    public record LoanHistoryRow(String borrowedAt, String itemTitle, String memberName, String returnedAt) {
    }

    public void recordLoan(String itemId, String memberId) {
        String sql = "INSERT INTO loans (item_id, member_id, borrowed_at, returned_at) VALUES (?, ?, ?, NULL)";
        String now = LocalDateTime.now().format(FMT);

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, itemId);
            ps.setString(2, memberId);
            ps.setString(3, now);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not record the loan of " + itemId, e);
        }
    }

    public void recordReturn(String itemId) {
        String sql = "UPDATE loans SET returned_at = ? WHERE item_id = ? AND returned_at IS NULL";
        String now = LocalDateTime.now().format(FMT);

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, now);
            ps.setString(2, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not record return of " + itemId, e);
        }
    }

    public List<OpenLoan> findOpenLoans() {
        String sql = "SELECT item_id, member_id, borrowed_at FROM loans WHERE returned_at IS NULL ORDER BY borrowed_at";
        List<OpenLoan> openLoans = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                openLoans.add(new OpenLoan(
                        rs.getString("item_id"),
                        rs.getString("member_id"),
                        rs.getString("borrowed_at")
                ));
            }
            return openLoans;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load open loans", e);
        }
    }

    public List<LoanHistoryRow> history() {
        String sql = """
            SELECT l.borrowed_at, i.title, m.name, COALESCE(l.returned_at, '(on loan)') AS returned_at
            FROM loans l
            JOIN items i ON l.item_id = i.id
            JOIN members m ON l.member_id = m.id
            ORDER BY l.borrowed_at DESC
            """;
        List<LoanHistoryRow> rows = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new LoanHistoryRow(
                        rs.getString("borrowed_at"),
                        rs.getString("title"),
                        rs.getString("name"),
                        rs.getString("returned_at")
                ));
            }
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load loan history", e);
        }
    }

    public int countOverdue(int days) {
        String sql = "SELECT COUNT(*) FROM loans WHERE returned_at IS NULL AND borrowed_at < ?";
        String cutoff = LocalDateTime.now().minusDays(Math.max(0, days)).format(FMT);

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cutoff);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not count overdue loans", e);
        }
    }
}