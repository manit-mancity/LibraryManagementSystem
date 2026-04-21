package dao;

import model.Librarian;
import model.Member;
import model.User;
import util.DBConnection;

import java.sql.*;

/**
 * ============================================================
 *  CLASS: UserDAOImpl  (Data Access Layer)
 * ============================================================
 *  Implements user database operations including login lookup.
 *
 *  OOP Concepts Demonstrated:
 *  → POLYMORPHISM: Returns a User reference that actually points
 *    to either a Member or Librarian object, depending on the
 *    'role' column value in the database.
 *    (This is "upcasting" — subclass stored as parent type.)
 * ============================================================
 */
public class UserDAOImpl implements UserDAO {

    // ──────────────────────────────────────────────────────────
    //  LOGIN
    // ──────────────────────────────────────────────────────────
    /**
     * Checks the users table for a matching email + password.
     * Returns a polymorphic User (Member or Librarian).
     */
    @Override
    public User login(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int    userId = rs.getInt("user_id");
                String name   = rs.getString("name");
                String em     = rs.getString("email");
                String pass   = rs.getString("password");
                String role   = rs.getString("role");

                // ── POLYMORPHISM in action ─────────────────────
                // Depending on role, we return the right subclass.
                // The caller receives a "User" reference but the
                // actual object is Member or Librarian.
                if ("LIBRARIAN".equals(role)) {
                    return new Librarian(userId, name, em, pass);
                } else {
                    return new Member(userId, name, em, pass);
                }
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] login: " + e.getMessage());
        }
        return null;  // Credentials not found → login failed
    }

    // ──────────────────────────────────────────────────────────
    //  REGISTER NEW USER
    // ──────────────────────────────────────────────────────────
    /**
     * Inserts a new MEMBER row into the users table.
     * Returns null on success, or an error message string.
     */
    @Override
    public String registerUser(String name, String email, String password) {
        // Check email isn't already taken
        if (emailExists(email)) {
            return "An account with this email already exists.";
        }

        String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, 'MEMBER')";

        try (java.sql.Connection conn = util.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, password);

            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Registration failed. Please try again.";

        } catch (java.sql.SQLException e) {
            System.out.println("[DB ERROR] registerUser: " + e.getMessage());
            return "Database error: " + e.getMessage();
        }
    }

    // ──────────────────────────────────────────────────────────
    //  EMAIL EXISTS CHECK
    // ──────────────────────────────────────────────────────────
    @Override
    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        try (java.sql.Connection conn = util.DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());
            java.sql.ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;

        } catch (java.sql.SQLException e) {
            System.out.println("[DB ERROR] emailExists: " + e.getMessage());
        }
        return false;
    }

    // ──────────────────────────────────────────────────────────
    //  GET USER BY ID
    // ──────────────────────────────────────────────────────────
    @Override
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String name  = rs.getString("name");
                String email = rs.getString("email");
                String pass  = rs.getString("password");
                String role  = rs.getString("role");

                if ("LIBRARIAN".equals(role)) {
                    return new Librarian(userId, name, email, pass);
                } else {
                    return new Member(userId, name, email, pass);
                }
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] getUserById: " + e.getMessage());
        }
        return null;
    }
}