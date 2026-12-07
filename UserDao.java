package placement;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Login users. */
public final class UserDao {
    static final String SQL_FIND = "SELECT password_hash FROM users WHERE username = ?";
    static final String SQL_COUNT = "SELECT COUNT(*) FROM users";
    static final String SQL_INSERT = "INSERT INTO users (username, password_hash) VALUES (?, ?)";

    private UserDao() {}

    public static boolean check(String username, String password) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(SQL_FIND)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                byte[] stored = rs.getString(1).getBytes(StandardCharsets.UTF_8);
                byte[] given = Db.sha256(password).getBytes(StandardCharsets.UTF_8);
                return MessageDigest.isEqual(stored, given);
            }
        }
    }

    /** Creates the first admin (admin / admin123) when the users table is empty. */
    public static boolean ensureAdmin() throws SQLException {
        try (Connection c = Db.get()) {
            try (PreparedStatement ps = c.prepareStatement(SQL_COUNT); ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    return false;
                }
            }
            try (PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
                ps.setString(1, "admin");
                ps.setString(2, Db.sha256("admin123"));
                ps.executeUpdate();
            }
            return true;
        }
    }
}
