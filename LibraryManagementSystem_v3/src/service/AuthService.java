package service;

import dao.UserDAO;
import dao.UserDAOImpl;
import model.User;

/**
 * ============================================================
 *  CLASS: AuthService  (Business Logic / Service Layer)
 * ============================================================
 *  Handles user authentication (login) logic.
 *
 *  Keeps the currently logged-in user in memory so the menu
 *  can check who is logged in at any time.
 * ============================================================
 */
public class AuthService {

    private final UserDAO userDAO;

    // The currently logged-in user (null if no one is logged in)
    private User currentUser;

    public AuthService() {
        this.userDAO = new UserDAOImpl();
        this.currentUser = null;
    }

    // ──────────────────────────────────────────────────────────
    //  LOGIN
    // ──────────────────────────────────────────────────────────
    /**
     * Attempt to log in with email + password.
     * On success, stores the user in currentUser and returns true.
     */
    public boolean login(String email, String password) {
        if (email == null || password == null) return false;

        User user = userDAO.login(email.trim(), password.trim());
        if (user != null) {
            this.currentUser = user;
            return true;
        }
        return false;
    }

    // ──────────────────────────────────────────────────────────
    //  LOGOUT
    // ──────────────────────────────────────────────────────────
    public void logout() {
        this.currentUser = null;
    }

    // ──────────────────────────────────────────────────────────
    //  STATUS HELPERS
    // ──────────────────────────────────────────────────────────
    public boolean isLoggedIn()     { return currentUser != null; }
    public User    getCurrentUser() { return currentUser;         }

    /**
     * Returns true if the logged-in user is a Librarian.
     * Librarians have full CRUD access; Members have read-only.
     */
    public boolean isLibrarian() {
        return isLoggedIn() && "LIBRARIAN".equals(currentUser.getRole());
    }

    // ──────────────────────────────────────────────────────────
    //  REGISTER NEW MEMBER
    // ──────────────────────────────────────────────────────────
    /**
     * Validates registration fields then delegates to DAO.
     * Returns null on success, or an error message string.
     */
    public String register(String name, String email,
                           String password, String confirmPassword) {

        // Input validation
        if (name == null || name.trim().isEmpty()) {
            return "Full name cannot be empty.";
        }
        if (name.trim().length() < 2) {
            return "Name must be at least 2 characters.";
        }
        if (!util.InputValidator.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (!util.InputValidator.isValidPassword(password)) {
            return "Password must be at least 6 characters.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }

        return userDAO.registerUser(name.trim(), email.trim(), password);
    }
}