package dao;

import model.User;

/**
 * ============================================================
 *  INTERFACE: UserDAO  (Data Access Layer)
 * ============================================================
 *  Defines the contract for user-related database operations.
 *  Primarily used for authentication (login).
 * ============================================================
 */
public interface UserDAO {

    /**
     * Attempt to find a user by email and password.
     * Returns the matching User (as Member or Librarian subclass),
     * or null if credentials are invalid.
     */
    User login(String email, String password);

    /**
     * Retrieve a user by their unique ID.
     */
    User getUserById(int userId);

    /**
     * Register a new Member account.
     * @return null on success, or an error message string.
     */
    String registerUser(String name, String email, String password);

    /**
     * Check if an email address is already taken.
     * @return true if the email already exists in the database.
     */
    boolean emailExists(String email);
}