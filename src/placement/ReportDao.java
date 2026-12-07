package placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import placement.Models.BranchStat;
import placement.Models.CompanyStat;
import placement.Models.Placement;
import placement.Models.Student;
import placement.Models.Summary;

/** Report queries: JOIN, LEFT JOIN, GROUP BY, COUNT, SUM(CASE ...). Great for viva questions. */
public final class ReportDao {
    static final String SQL_SUMMARY =
            "SELECT (SELECT COUNT(*) FROM students), "
            + "(SELECT COUNT(*) FROM companies), "
            + "(SELECT COUNT(*) FROM applications), "
            + "(SELECT COUNT(DISTINCT student_id) FROM applications WHERE status = 'Selected')";

    // LEFT JOIN so companies with zero applicants still appear.
    static final String SQL_COMPANY_STATS =
            "SELECT c.name, COUNT(a.id) AS applicants, "
            + "COALESCE(SUM(CASE WHEN a.status = 'Selected' THEN 1 ELSE 0 END), 0) AS selected "
            + "FROM companies c LEFT JOIN applications a ON a.company_id = c.id "
            + "GROUP BY c.id, c.name ORDER BY selected DESC, applicants DESC, c.name";

    // A student counts as placed if at least one application is 'Selected'.
    static final String SQL_BRANCH_STATS =
            "SELECT s.branch, COUNT(DISTINCT s.id) AS total, "
            + "COUNT(DISTINCT CASE WHEN a.status = 'Selected' THEN s.id END) AS placed "
            + "FROM students s LEFT JOIN applications a ON a.student_id = s.id "
            + "GROUP BY s.branch ORDER BY s.branch";

    static final String SQL_PLACEMENTS =
            "SELECT s.name AS student, s.branch, c.name AS company, c.role_offered, c.package_lpa "
            + "FROM applications a "
            + "JOIN students s ON s.id = a.student_id "
            + "JOIN companies c ON c.id = a.company_id "
            + "WHERE a.status = 'Selected' "
            + "ORDER BY c.package_lpa DESC, s.name";

    // LEFT JOIN + IS NULL finds students with no applications at all.
    static final String SQL_NOT_APPLIED =
            "SELECT s.id, s.name, s.email, s.branch, s.cgpa, s.study_year "
            + "FROM students s LEFT JOIN applications a ON a.student_id = s.id "
            + "WHERE a.id IS NULL ORDER BY s.name";

    private ReportDao() {}

    public static Summary summary() throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_SUMMARY);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return new Summary(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4));
        }
    }

    public static List<CompanyStat> companyStats() throws SQLException {
        List<CompanyStat> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_COMPANY_STATS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new CompanyStat(rs.getString("name"), rs.getInt("applicants"), rs.getInt("selected")));
            }
        }
        return list;
    }

    public static List<BranchStat> branchStats() throws SQLException {
        List<BranchStat> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_BRANCH_STATS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new BranchStat(rs.getString("branch"), rs.getInt("total"), rs.getInt("placed")));
            }
        }
        return list;
    }

    public static List<Placement> placements() throws SQLException {
        List<Placement> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_PLACEMENTS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Placement(rs.getString("student"), rs.getString("branch"),
                        rs.getString("company"), rs.getString("role_offered"), rs.getDouble("package_lpa")));
            }
        }
        return list;
    }

    public static List<Student> notApplied() throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_NOT_APPLIED);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                        rs.getString("branch"), rs.getDouble("cgpa"), rs.getInt("study_year")));
            }
        }
        return list;
    }
}
