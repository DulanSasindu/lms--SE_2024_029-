package lms.dao;

import lms.exception.DataAccessException;
import lms.model.Member;
import lms.model.Staff;
import lms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    public void insert(Member member) {
        String sql = "INSERT INTO members (id, name, type) VALUES (?, ?, ?)";
        String type = (member instanceof Staff) ? "STAFF" : "STUDENT";

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, member.getMemberId());
            ps.setString(2, member.getName());
            ps.setString(3, type);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not insert member " + member.getMemberId(), e);
        }
    }

    public List<Member> findAll() {
        String sql = "SELECT id, name, type FROM members ORDER BY id";
        List<Member> members = new ArrayList<>();

        try (Connection con = Database.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                String type = rs.getString("type");

                Member member = switch (type) {
                    case "STAFF" -> new Staff(id, name);
                    case "STUDENT" -> new Student(id, name);
                    default -> throw new DataAccessException("Unknown member type: " + type, null);
                };
                members.add(member);
            }
            return members;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load members", e);
        }
    }
}