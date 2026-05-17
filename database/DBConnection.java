package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection — singleton-style helper that provides JDBC connections
 * to the central MySQL database hosted at HQ (Nairobi).
 *
 * Edit DB_URL, DB_USER, and DB_PASS to match your environment.
 */
public class DBConnection {

    // ── Configuration ────────────────────────────────────────────────────────
    private static final String REMOTE_DB_URL = "jdbc:mysql://192.168.8.111/drink_distribution"
                                        + "?useSSL=false&serverTimezone=Africa/Nairobi&connectTimeout=2000";
    private static final String LOCAL_DB_URL  = "jdbc:mysql://localhost:3306/drink_distribution"
                                        + "?useSSL=false&serverTimezone=Africa/Nairobi";
    private static final String DB_USER = "mason";
    private static final String DB_PASS = "12345678";

    // Load the MySQL JDBC driver once when the class is first referenced.
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(
                "MySQL JDBC Driver not found. Add mysql-connector-java to the classpath.\n" + e);
        }
    }

    /**
     * Returns a fresh {@link Connection} to the database.
     * Callers are responsible for closing the connection (use try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Attempt Remote HQ First
            return DriverManager.getConnection(REMOTE_DB_URL, DB_USER, DB_PASS);
        } catch (SQLException e) {
            System.err.println("\n[WARN] HQ Database Offline! Falling back to Local Database...");
            try {
                // Attempt Local Fallback
                Connection localConn = DriverManager.getConnection(LOCAL_DB_URL, DB_USER, DB_PASS);
                System.err.println("[OFFLINE MODE] Successfully routed to Local Database.");
                return localConn;
            } catch (SQLException ex) {
                System.err.println("\n[CRITICAL] BOTH Remote and Local Databases Failed!");
                System.err.println("  REMOTE  : " + REMOTE_DB_URL);
                System.err.println("  LOCAL   : " + LOCAL_DB_URL);
                System.err.println("  USER    : " + DB_USER);
                System.err.println("  ERROR   : " + ex.getMessage());
                System.err.println("  ADVICE  : Ensure Local MySQL is running and the 'drink_distribution' database exists.\n");
                throw ex;
            }
        }
    }

    // Prevent instantiation — utility class only.
    private DBConnection() {}
}
