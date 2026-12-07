package placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import placement.Models.Application;

/** All SQL for applications (student X applied to company Y). */
public final class ApplicationDao {
    public static final List<String> STATUSES = List.of("Applied", "Shortlisted", "Rejected", "Selected");

    public enum ApplyResult { OK, NOT_ELIGIBLE, DUPLICATE }

    static final String SQL_LIST =
            "SELECT a.id, s.name AS student_name, c.name AS company_name, a.status, a.applied_on "
            + "FROM applications a "
            + "JOIN students s ON s.id = a.student_id "
            + "JOIN companies c ON c.id = a.company_id "
            + "WHERE (? = '' OR a.status = ?) AND (? = 0 OR a.company_id = ?) "
            + "ORDER BY a.applied_on DESC, a.id DESC";

    // Inserts a row only when the student's CGPA meets the company's minimum CGPA.
    static final String SQL_APPLY =
            "INSERT INTO applications (student_id, company_id, status) "
            + "SELECT s.id, c.id, 'Applied' FROM students s CROSS JOIN companies c "
            + "WHERE s.id = ? AND c.id = ? AND s.cgpa >= c.min_cgpa";

    static final String SQL_STATUS = "UPDATE applications SET status = ? WHERE id = ?";
    static final String SQL_DELETE = "DELETE FROM applications WHERE id = ?";

    private ApplicationDao() {}

    public static List<Application> list(String status, int companyId) throws SQLException {
        List<Application> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_LIST)) {
            ps.setString(1, status);
            ps.setString(2, status);
            ps.setInt(3, companyId);
            ps.setInt(4, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Application(rs.getInt("id"), rs.getString("student_name"),
                            rs.getString("company_name"), rs.getString("status"),
                            rs.getString("applied_on")));
                }
            }
        }
        return list;
    }

    public static ApplyResult apply(int studentId, int companyId) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_APPLY)) {
            ps.setInt(1, studentId);
            ps.setInt(2, companyId);
            return ps.executeUpdate() == 1 ? ApplyResult.OK : ApplyResult.NOT_ELIGIBLE;
        } catch (SQLException e) {
            if (Db.isConstraintViolation(e)) {
                return ApplyResult.DUPLICATE; // UNIQUE (student_id, company_id)
            }
            throw e;
        }
    }

    public static boolean updateStatus(int id, String status) throws SQLException {
        if (!STATUSES.contains(status)) {
            return false;
        }
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_STATUS)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
            return true;
        }
    }

    public static void delete(int id) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
