package model;

/**
 * ============================================================
 *  CLASS: Member  (Model Layer — extends User)
 * ============================================================
 *  Represents a regular library member (borrower).
 *
 *  OOP Concepts Demonstrated:
 *  → INHERITANCE: Inherits all fields/methods from User.
 *  → POLYMORPHISM (Method Overriding): Overrides getRole()
 *    to return "MEMBER".
 *  → Has an extra field: membershipType (unique to members).
 * ============================================================
 */
public class Member extends User {

    // Extra field specific to Member (not in User)
    private String membershipType;  // e.g., "Standard", "Premium"

    // ── Constructor ──────────────────────────────────────────
    public Member(int userId, String name, String email,
                  String password, String membershipType) {
        // Call the parent (User) constructor using super()
        super(userId, name, email, password);
        this.membershipType = membershipType;
    }

    // Convenience constructor with default membership type
    public Member(int userId, String name, String email, String password) {
        super(userId, name, email, password);
        this.membershipType = "Standard";
    }

    // ── Getter / Setter for the extra field ──────────────────
    public String getMembershipType()              { return membershipType; }
    public void   setMembershipType(String type)   { this.membershipType = type; }

    // ── POLYMORPHISM: Override getRole() from User ────────────
    /**
     * This method is defined as abstract in User.
     * Member overrides it to return its specific role.
     */
    @Override
    public String getRole() {
        return "MEMBER";
    }

    // ── toString: Extends the parent toString ─────────────────
    @Override
    public String toString() {
        return super.toString() + " | Membership: " + membershipType;
    }
}
