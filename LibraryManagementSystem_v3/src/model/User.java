package model;

/**
 * ============================================================
 *  ABSTRACT CLASS: User  (Model Layer)
 * ============================================================
 *  Base class for all users in the library system.
 *
 *  OOP Concepts Demonstrated:
 *  → ABSTRACTION: This class is abstract — it CANNOT be
 *    instantiated directly. You must use a subclass (Member
 *    or Librarian) instead.
 *  → INHERITANCE: Member and Librarian both extend this class
 *    and inherit its fields and methods.
 *  → The abstract method getRole() forces every subclass to
 *    define its own role string.
 * ============================================================
 */
public abstract class User {

    // ── Private fields (Encapsulation) ───────────────────────
    private int    userId;    // Primary key from DB
    private String name;      // Full name
    private String email;     // Email (also used as login)
    private String password;  // Password

    // ── Constructor ──────────────────────────────────────────
    public User(int userId, String name, String email, String password) {
        this.userId   = userId;
        this.name     = name;
        this.email    = email;
        this.password = password;
    }

    // ── Getters ───────────────────────────────────────────────
    public int    getUserId()  { return userId;   }
    public String getName()    { return name;     }
    public String getEmail()   { return email;    }
    public String getPassword(){ return password; }

    // ── Setters ───────────────────────────────────────────────
    public void setUserId(int userId)       { this.userId   = userId;   }
    public void setName(String name)        { this.name     = name;     }
    public void setEmail(String email)      { this.email    = email;    }
    public void setPassword(String password){ this.password = password; }

    // ── Abstract Method ───────────────────────────────────────
    /**
     * Every subclass MUST provide its own implementation.
     * → Member  returns "MEMBER"
     * → Librarian returns "LIBRARIAN"
     *
     * This is ABSTRACTION in action.
     */
    public abstract String getRole();

    // ── toString ─────────────────────────────────────────────
    @Override
    public String toString() {
        return String.format("User[id=%d, name=%s, email=%s, role=%s]",
                userId, name, email, getRole());
    }
}
