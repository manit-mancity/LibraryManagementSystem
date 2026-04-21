package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * ============================================================
 *  CLASS: DBConnection  (Utility Layer)
 * ============================================================
 *  Manages the JDBC connection to the MySQL database.
 *
 *  How JDBC works (step-by-step):
 *  1. Load the MySQL JDBC Driver (done automatically in JDBC 4+)
 *  2. Provide a connection URL: jdbc:mysql://host:port/database
 *  3. Supply username and password
 *  4. DriverManager.getConnection() opens a socket to MySQL
 *     and returns a Connection object
 *
 *  ⚠️  IMPORTANT: Change DB_URL, DB_USER, DB_PASS to match
 *  your local MySQL setup before running the project.
 * ============================================================
 */
public class DBConnection {

    // ── Database Configuration ────────────────────────────────
    // Format: jdbc:mysql://<host>:<port>/<database_name>
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/library_db";

    private static final String DB_USER = "root";       // ← Change to your MySQL username
    private static final String DB_PASS = "1909";       // ← Change to your MySQL password

    // Optional JDBC parameters appended to the URL:
    // useSSL=false           → disables SSL warnings in dev
    // allowPublicKeyRetrieval=true → needed for some MySQL 8 configs
    private static final String DB_URL_FULL =
        DB_URL + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    /**
     * Opens and returns a new database Connection.
     *
     * Called by every DAO method that needs to talk to MySQL.
     * The caller is responsible for closing the connection
     * (typically done automatically via try-with-resources).
     *
     * @return  A live Connection object.
     * @throws  SQLException if the connection fails.
     */
    public static Connection getConnection() throws SQLException {
        // DriverManager reads the URL and creates a connection
        return DriverManager.getConnection(DB_URL_FULL, DB_USER, DB_PASS);
    }

    /**
     * Quick test method — run this alone to verify your
     * database credentials and connectivity before the full app.
     */
    public static void testConnection() {
        System.out.println("Testing database connection...");
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅  Connected to MySQL successfully!");
            }
        } catch (SQLException e) {
            System.out.println("❌  Connection failed: " + e.getMessage());
            System.out.println("    Check your DB_URL, DB_USER, and DB_PASS.");
        }
    }
}
