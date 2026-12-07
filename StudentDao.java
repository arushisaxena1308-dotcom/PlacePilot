package placement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import placement.Models.Student;

/** All SQL for the students table. */
public final class StudentDao {
    static final String SQL_SEARCH =
            "SELECT id, name, email, branch, cgpa, study_year FROM students "
            + "WHERE (name LIKE ? OR email LIKE ?) AND (? = '' OR branch = ?) ORDER BY name";
    static final String SQL_FIND =
            "SELECT id, name, email, branch, cgpa, study_year FROM students WHERE id = ?";
    static final String SQL_INSERT =
            "INSERT INTO students (name, email, branch, cgpa, study_year) VALUES (?, ?, ?, ?, ?)";
    static final String SQL_UPDATE =
            "UPDATE students SET name = ?, email = ?, branch = ?, cgpa = ?, study_year = ? WHERE id = ?";
    static final String SQL_DELETE = "DELETE FROM students WHERE id = ?";
    static final String SQL_BRANCHES = "SELECT DISTINCT branch FROM students ORDER BY branch";
    static final String SQL_ALL_BY_NAME =
            "SELECT id, name, email, branch, cgpa, study_year FROM students ORDER BY name";

    private StudentDao() {}

    private static Student map(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                rs.getString("branch"), rs.getDouble("cgpa"), rs.getInt("study_year"));
    }

    public static List<Student> search(String text, String branch) throws SQLException {
        List<Student> list = new ArrayList<>();
        String like = "%" + text + "%";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_SEARCH)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, branch);
            ps.setString(4, branch);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public static List<Student> all() throws SQLException {
        List<Student> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_ALL_BY_NAME);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public static Student find(int id) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_FIND)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public static List<String> branches() throws SQLException {
        List<String> list = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_BRANCHES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        }
        return list;
    }

    public static void add(Student s) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
            ps.setString(1, s.name());
            ps.setString(2, s.email());
            ps.setString(3, s.branch());
            ps.setDouble(4, s.cgpa());
            ps.setInt(5, s.year());
            ps.executeUpdate();
        }
    }

    public static void update(Student s) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, s.name());
            ps.setString(2, s.email());
            ps.setString(3, s.branch());
            ps.setDouble(4, s.cgpa());
            ps.setInt(5, s.year());
            ps.setInt(6, s.id());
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
