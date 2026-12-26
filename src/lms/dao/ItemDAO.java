package lms.dao;

import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public void insert(LibraryItem item) {
        String sql = "INSERT INTO items (id, type, title, detail) VALUES (?, ?, ?, ?)";
        String type = item.getClass().getSimpleName();
        String detail = extractDetail(item);

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, type);
            ps.setString(3, item.getTitle());
            ps.setString(4, detail);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not insert item " + item.getId(), e);
        }
    }

    public List<LibraryItem> findAll() {
        String sql = "SELECT id, type, title, detail FROM items ORDER BY id";
        List<LibraryItem> items = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                String type = rs.getString("type");
                String title = rs.getString("title");
                String detail = rs.getString("detail");

                LibraryItem item = switch (type) {
                    case "Book" -> new Book(id, title, detail);
                    case "DVD" -> new DVD(id, title, parseMinutes(detail));
                    case "Magazine" -> new Magazine(id, title, parseIssue(detail));
                    default -> throw new DataAccessException("Unknown item type: " + type, null);
                };
                items.add(item);
            }
            return items;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load items", e);
        }
    }

    private String extractDetail(LibraryItem item) {
        if (item instanceof Book book) {
            return book.getAuthor();
        }
        if (item instanceof DVD dvd) {
            return String.valueOf(dvd.getDurationMinutes());
        }
        if (item instanceof Magazine mag) {
            return String.valueOf(mag.getIssueNumber());
        }
        return item.toString();
    }

    private int parseMinutes(String detail) {
        String digits = detail.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    private int parseIssue(String detail) {
        String digits = detail.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }
}