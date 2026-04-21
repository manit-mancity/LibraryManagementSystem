package service;

import dao.UserDAO;
import dao.UserDAOImpl;
import model.User;
import util.InputValidator;

import java.sql.*;
import java.util.ArrayList;

/**
 * ============================================================
 *  CLASS: MemberService  (Business Logic / Service Layer)
 * ============================================================
 *  Handles all user/member management operations:
 *  → Get all users (for MembersPanel table)
 *  → Change a user's role (promote/demote)
 *  → Delete a user account
 *  → Update profile (name + email)
 *  → Change password (with current password verification)
 * ============================================================
 */
public class MemberService {

    private final UserDAO userDAO;

    public MemberService() {
        this.userDAO = new UserDAOImpl();
    }

    // ──────────────────────────────────────────────────────────
    //  GET ALL USERS
    // ──────────────────────────────────────────────────────────
    /**
     * Returns every user in the users table.
     * Used by MembersPanel to populate the table.
     */
    public ArrayList<User> getAllUsers() {
        ArrayList<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY role, name";

        try (Connection conn = util.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int    id    = rs.getInt("user_id");
                String name  = rs.getString("name");
                String email = rs.getString("email");
                String pass  = rs.getString("password");
                String role  = rs.getString("role");

                User user = role.equals("LIBRARIAN")
                        ? new model.Librarian(id, name, email, pass)
                        : new model.Member(id, name, email, pass);
                users.add(user);
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] getAllUsers: " + e.getMessage());
        }
        return users;
    }

    // ──────────────────────────────────────────────────────────
    //  CHANGE ROLE  (promote / demote)
    // ──────────────────────────────────────────────────────────
    /**
     * Updates the role column for a given user.
     * @param userId   The user to update.
     * @param newRole  Either "LIBRARIAN" or "MEMBER".
     * @return null on success, error message on failure.
     */
    public String changeRole(int userId, String newRole) {
        if (!newRole.equals("LIBRARIAN") && !newRole.equals("MEMBER")) {
            return "Invalid role. Must be LIBRARIAN or MEMBER.";
        }

        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        try (Connection conn = util.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newRole);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "User not found.";

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    // ──────────────────────────────────────────────────────────
    //  DELETE USER
    // ──────────────────────────────────────────────────────────
    public String deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = util.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "User not found.";

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    // ──────────────────────────────────────────────────────────
    //  UPDATE PROFILE  (name + email)
    // ──────────────────────────────────────────────────────────
    /**
     * Validates and updates name and email for a user.
     * @return null on success, error message on failure.
     */
    public String updateProfile(int userId, String name, String email) {
        if (!InputValidator.isNotBlank(name) || name.length() < 2) {
            return "Name must be at least 2 characters.";
        }
        if (!InputValidator.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }

        // Check if email is taken by a DIFFERENT user
        String checkSql = "SELECT user_id FROM users WHERE email = ? AND user_id != ?";
        try (Connection conn = util.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(checkSql)) {

            ps.setString(1, email.trim().toLowerCase());
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return "That email address is already in use.";

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }

        String updateSql = "UPDATE users SET name = ?, email = ? WHERE user_id = ?";
        try (Connection conn = util.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {

            ps.setString(1, name.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setInt(3, userId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Update failed.";

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    // ──────────────────────────────────────────────────────────
    //  CHANGE PASSWORD
    // ──────────────────────────────────────────────────────────
    /**
     * Verifies current password first, then updates to new one.
     * @return null on success, error message on failure.
     */
    public String changePassword(int userId, String currentPassword,
                                 String newPassword, String confirmPassword) {

        if (!InputValidator.isNotBlank(currentPassword)) {
            return "Please enter your current password.";
        }
        if (!InputValidator.isValidPassword(newPassword)) {
            return "New password must be at least 6 characters.";
        }
        if (!newPassword.equals(confirmPassword)) {
            return "New passwords do not match.";
        }
        if (newPassword.equals(currentPassword)) {
            return "New password must be different from current password.";
        }

        // Verify current password is correct
        String verifySql = "SELECT COUNT(*) FROM users WHERE user_id = ? AND password = ?";
        try (Connection conn = util.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(verifySql)) {

            ps.setInt(1, userId);
            ps.setString(2, currentPassword);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                return "Current password is incorrect.";
            }

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }

        // Update to new password
        String updateSql = "UPDATE users SET password = ? WHERE user_id = ?";
        try (Connection conn = util.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSql)) {

            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            int rows = ps.executeUpdate();
            return rows > 0 ? null : "Password update failed.";

        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }
}