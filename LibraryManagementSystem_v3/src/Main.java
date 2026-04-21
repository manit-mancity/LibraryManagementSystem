import ui.LibraryMenu;
import util.DBConnection;

/**
 * ============================================================
 *  CLASS: Main  (Application Entry Point)
 * ============================================================
 *  The starting point of the entire application.
 *  Java always begins execution from the main() method.
 *
 *  What it does:
 *  1. Tests the database connection first.
 *  2. If connected, hands off to LibraryMenu to run the app.
 *  3. If not connected, prints a helpful error and exits.
 * ============================================================
 */
public class Main {

    public static void main(String[] args) {

        System.out.println("\n  Starting Library Management System...\n");

        // Step 1: Verify database connection before showing the menu
        try {
            // This will throw SQLException if connection fails
            java.sql.Connection conn = util.DBConnection.getConnection();
            conn.close();  // Just testing — close immediately
            System.out.println("  ✅  Database connection established.\n");

        } catch (java.sql.SQLException e) {
            System.out.println("  ❌  Could not connect to MySQL!");
            System.out.println("  ─────────────────────────────────────────");
            System.out.println("  Troubleshooting steps:");
            System.out.println("  1. Make sure MySQL Server is running.");
            System.out.println("  2. Open util/DBConnection.java and verify:");
            System.out.println("       DB_URL  = jdbc:mysql://localhost:3306/library_db");
            System.out.println("       DB_USER = your MySQL username");
            System.out.println("       DB_PASS = your MySQL password");
            System.out.println("  3. Make sure you ran library_db.sql in MySQL.");
            System.out.println("  4. Make sure mysql-connector-java.jar is in your classpath.");
            System.out.println("  ─────────────────────────────────────────");
            System.out.println("  Error details: " + e.getMessage());
            System.exit(1);  // Stop the application
        }

        // Step 2: Launch the console UI
        LibraryMenu menu = new LibraryMenu();
        menu.start();
    }
}
