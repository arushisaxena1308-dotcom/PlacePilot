package placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import placement.Models.Company;

/** All SQL for the companies table. */
public final class CompanyDao {
    static final String SQL_ALL =
            "SELECT id, name, role_offered, package_lpa, min_cgpa FROM companies ORDER BY name";
    static final String SQL_FIND =
            "SELECT id, name, role_offered, package_lpa, min_cgpa FROM companies WHERE id = ?";
    static final String SQL_INSERT =
            "INSERT INTO companies (name, role_offered, package_lpa, min_cgpa) VALUES (?, ?, ?, ?)";
    static final String SQL_UPDATE =
            "UPDATE companies SET name = ?, role_offered = ?, package_lpa = ?, min_cgpa = ? WHERE id = ?";
    static final String SQL_DELETE = "DELETE FROM companies WHERE id = ?";

    private CompanyDao() {}

    private static Company map(ResultSet rs) throws SQLException {
        return new Company(rs.getInt("id"), rs.getString("name"), rs.getString("role_offered"),
                rs.getDouble("package_lpa"), rs.getDouble("min_cgpa"));
    }

    public static List<Company> all() throws SQLException {
        List<Company> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public static Company find(int id) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_FIND)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public static void add(Company co) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setString(1, co.name());
            ps.setString(2, co.role());
            ps.setDouble(3, co.packageLpa());
            ps.setDouble(4, co.minCgpa());
            ps.executeUpdate();
        }
    }

    public static void update(Company co) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, co.name());
            ps.setString(2, co.role());
            ps.setDouble(3, co.packageLpa());
            ps.setDouble(4, co.minCgpa());
            ps.setInt(5, co.id());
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
