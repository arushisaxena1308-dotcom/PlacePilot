package placement;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import placement.Models.Interview;

/** All SQL for interview schedules. */
public final class InterviewDao {
    static final String SQL_LIST =
            "SELECT i.id, s.name AS student_name, c.name AS company_name, "
            + "i.round_name, i.interview_date, i.remarks "
            + "FROM interviews i "
            + "JOIN applications a ON a.id = i.application_id "
            + "JOIN students s ON s.id = a.student_id "
            + "JOIN companies c ON c.id = a.company_id "
            + "ORDER BY i.interview_date, i.id";
    static final String SQL_INSERT =
            "INSERT INTO interviews (application_id, round_name, interview_date, remarks) VALUES (?, ?, ?, ?)";
    static final String SQL_DELETE = "DELETE FROM interviews WHERE id = ?";

    private InterviewDao() {}

    public static List<Interview> list() throws SQLException {
        List<Interview> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_LIST);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Interview(rs.getInt("id"), rs.getString("student_name"),
                        rs.getString("company_name"), rs.getString("round_name"),
                        rs.getString("interview_date"), rs.getString("remarks")));
            }
        }
        return list;
    }

    public static void add(int applicationId, String round, LocalDate date, String remarks) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setInt(1, applicationId);
            ps.setString(2, round);
            ps.setDate(3, Date.valueOf(date));
            ps.setString(4, remarks);
            ps.executeUpdate();
        }
    }

    public static void delete(int id) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
