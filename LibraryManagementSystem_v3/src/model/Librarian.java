package model;

/**
 * ============================================================
 *  CLASS: Librarian  (Model Layer — extends User)
 * ============================================================
 *  Represents a librarian with administrative privileges.
 *
 *  OOP Concepts Demonstrated:
 *  → INHERITANCE: Inherits all fields/methods from User.
 *  → POLYMORPHISM (Method Overriding): Overrides getRole()
 *    to return "LIBRARIAN".
 *  → Has an extra field: employeeId (unique to librarians).
 * ============================================================
 */
public class Librarian extends User {

    // Extra field specific to Librarian
    private String employeeId;  // Staff employee ID

    // ── Constructor ──────────────────────────────────────────
    public Librarian(int userId, String name, String email,
                     String password, String employeeId) {
        // Call the parent (User) constructor
        super(userId, name, email, password);
        this.employeeId = employeeId;
    }

    // Convenience constructor without employeeId
    public Librarian(int userId, String name, String email, String password) {
        super(userId, name, email, password);
        this.employeeId = "EMP-" + userId;  // Auto-generate ID
    }

    // ── Getter / Setter ───────────────────────────────────────
    public String getEmployeeId()              { return employeeId; }
    public void   setEmployeeId(String empId)  { this.employeeId = empId; }

    // ── POLYMORPHISM: Override getRole() from User ────────────
    /**
     * Librarian returns its own role string.
     * Same method name as Member.getRole(), different behaviour.
     * This is runtime polymorphism (dynamic dispatch).
     */
    @Override
    public String getRole() {
        return "LIBRARIAN";
    }

    // ── toString ─────────────────────────────────────────────
    @Override
    public String toString() {
        return super.toString() + " | EmployeeID: " + employeeId;
    }
}
