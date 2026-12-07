package placement;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.Properties;

/** Reads db.properties and hands out JDBC connections. */
public final class Db {
    private static String url;
    private static String user;
    private static String password;

    private Db() {}

    public static void init() throws IOException {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        }
        url = p.getProperty("db.url");
        user = p.getProperty("db.user");
        password = p.getProperty("db.password", "");
        if (url == null || user == null) {
            throw new IOException("db.properties must contain db.url and db.user");
        }
    }

    /** A new connection per call keeps the code simple (a real app would use a connection pool). */
    public static Connection get() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** SQLSTATE 23xxx means an integrity constraint (UNIQUE, FOREIGN KEY, CHECK) was violated. */
    public static boolean isConstraintViolation(SQLException e) {
        String state = e.getSQLState();
        return state != null && state.startsWith("23");
    }

    public static String sha256(String text) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
