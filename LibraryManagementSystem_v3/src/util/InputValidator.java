package util;

/**
 * ============================================================
 *  CLASS: InputValidator  (Utility Layer)
 * ============================================================
 *  A collection of static validation helper methods used
 *  throughout the Service and UI layers.
 *
 *  Why a separate class?
 *  → DRY Principle (Don't Repeat Yourself): Instead of writing
 *    the same null/empty/range checks in every service method,
 *    we centralise them here.
 *  → All methods are static — no need to instantiate this class.
 *
 *  OOP Concept demonstrated: UTILITY CLASS DESIGN PATTERN
 *  (Static methods, private constructor to prevent instantiation)
 * ============================================================
 */
public class InputValidator {

    // Private constructor: prevents anyone from doing "new InputValidator()"
    private InputValidator() {
        throw new UnsupportedOperationException("Utility class — do not instantiate.");
    }

    // ──────────────────────────────────────────────────────────
    //  STRING VALIDATORS
    // ──────────────────────────────────────────────────────────

    /**
     * Returns true if the string is NOT null and NOT blank.
     * Example: isNotBlank("hello") → true
     *          isNotBlank("  ")    → false
     *          isNotBlank(null)    → false
     */
    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates that a string:
     * - Is not blank
     * - Is within the given min/max length bounds
     */
    public static boolean isValidLength(String value, int minLen, int maxLen) {
        if (!isNotBlank(value)) return false;
        int len = value.trim().length();
        return len >= minLen && len <= maxLen;
    }

    /**
     * Validates an email address using a simple regex pattern.
     * Checks for the format: something@something.something
     * This is a basic check — production apps use stricter rules.
     */
    public static boolean isValidEmail(String email) {
        if (!isNotBlank(email)) return false;
        // Regex: one or more chars, @, one or more chars, dot, 2+ chars
        return email.trim().matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$");
    }

    // ──────────────────────────────────────────────────────────
    //  NUMERIC VALIDATORS
    // ──────────────────────────────────────────────────────────

    /**
     * Returns true if value is within [min, max] inclusive.
     */
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    /**
     * Validates a publication year:
     * Must be between 1000 and the current year + 1
     * (allowing for recently published / upcoming releases).
     */
    public static boolean isValidYear(int year) {
        int currentYear = java.time.LocalDate.now().getYear();
        return year >= 1000 && year <= (currentYear + 1);
    }

    /**
     * Tries to parse a String as an integer.
     * Returns true if it succeeds.
     */
    public static boolean isInteger(String value) {
        if (!isNotBlank(value)) return false;
        try {
            Integer.parseInt(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // ──────────────────────────────────────────────────────────
    //  ID VALIDATORS
    // ──────────────────────────────────────────────────────────

    /**
     * A valid database ID must be a positive integer (≥ 1).
     */
    public static boolean isValidId(int id) {
        return id >= 1;
    }

    // ──────────────────────────────────────────────────────────
    //  PASSWORD VALIDATOR
    // ──────────────────────────────────────────────────────────

    /**
     * Checks password meets minimum requirements:
     * - At least 6 characters long
     * - Not blank
     * (For production, add digit + special character requirements)
     */
    public static boolean isValidPassword(String password) {
        return isNotBlank(password) && password.length() >= 6;
    }

    // ──────────────────────────────────────────────────────────
    //  COMBINED BOOK FIELD VALIDATOR
    //  Returns an error message, or null if everything is fine.
    // ──────────────────────────────────────────────────────────

    /**
     * Validates all fields needed to create or update a book.
     * @return null if valid, or a String describing the first error found.
     */
    public static String validateBookFields(String title, String author,
                                            String genre, int year) {
        if (!isNotBlank(title)) {
            return "Title cannot be empty.";
        }
        if (!isValidLength(title, 1, 200)) {
            return "Title must be between 1 and 200 characters.";
        }
        if (!isNotBlank(author)) {
            return "Author cannot be empty.";
        }
        if (!isValidLength(author, 2, 150)) {
            return "Author name must be between 2 and 150 characters.";
        }
        if (!isValidYear(year)) {
            return "Year must be between 1000 and " + (java.time.LocalDate.now().getYear() + 1);
        }
        return null;  // null = all valid
    }
}
