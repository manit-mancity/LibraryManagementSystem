package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * ============================================================
 *  CLASS: BookTransaction  (Model Layer)
 * ============================================================
 *  Represents a single BORROW or RETURN event in the library.
 *  Maps directly to the 'transactions' table in MySQL.
 *
 *  OOP Concepts Demonstrated:
 *  → ENCAPSULATION: All fields private with getters/setters.
 *  → Uses Java's LocalDate / LocalDateTime for type-safe dates
 *    (better than raw Strings for date arithmetic).
 *
 *  Each time a member borrows a book, one BORROW transaction
 *  is created.  When they return it, one RETURN transaction
 *  is created.  This gives a full audit trail.
 * ============================================================
 */
public class BookTransaction {

    // ── Enum: the two possible transaction types ──────────────
    /**
     * Using an enum instead of a plain String ensures only
     * valid values ("BORROW" or "RETURN") are ever stored.
     */
    public enum TransactionType {
        BORROW, RETURN
    }

    // ── Private fields (Encapsulation) ───────────────────────
    private int             transactionId;     // PK from DB
    private int             bookId;            // FK → books.book_id
    private int             userId;            // FK → users.user_id
    private TransactionType transactionType;   // BORROW or RETURN
    private LocalDateTime   transactionDate;   // When this happened
    private LocalDate       dueDate;           // Return deadline (BORROW only)
    private String          notes;             // Optional remark

    // Denormalised fields (fetched via JOIN — not in transactions table)
    // Stored here for convenient display without extra lookups.
    private String bookTitle;   // From books.title
    private String userName;    // From users.name

    // ── Formatter used in toString() ─────────────────────────
    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");
    private static final DateTimeFormatter D_FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    // ── Full Constructor ──────────────────────────────────────
    public BookTransaction(int transactionId, int bookId, int userId,
                           TransactionType type, LocalDateTime transactionDate,
                           LocalDate dueDate, String notes) {
        this.transactionId   = transactionId;
        this.bookId          = bookId;
        this.userId          = userId;
        this.transactionType = type;
        this.transactionDate = transactionDate;
        this.dueDate         = dueDate;
        this.notes           = notes;
    }

    // ── Constructor for creating a NEW transaction (no ID yet) ─
    public BookTransaction(int bookId, int userId, TransactionType type,
                           LocalDate dueDate) {
        this.bookId          = bookId;
        this.userId          = userId;
        this.transactionType = type;
        this.dueDate         = dueDate;
        this.transactionDate = LocalDateTime.now();
        this.notes           = "";
    }

    // ── Getters ───────────────────────────────────────────────
    public int             getTransactionId()   { return transactionId;   }
    public int             getBookId()          { return bookId;          }
    public int             getUserId()          { return userId;          }
    public TransactionType getTransactionType() { return transactionType; }
    public LocalDateTime   getTransactionDate() { return transactionDate; }
    public LocalDate       getDueDate()         { return dueDate;         }
    public String          getNotes()           { return notes;           }
    public String          getBookTitle()       { return bookTitle;       }
    public String          getUserName()        { return userName;        }

    // ── Setters ───────────────────────────────────────────────
    public void setTransactionId(int id)           { this.transactionId   = id;    }
    public void setBookTitle(String title)         { this.bookTitle       = title; }
    public void setUserName(String name)           { this.userName        = name;  }
    public void setNotes(String notes)             { this.notes           = notes; }
    public void setTransactionDate(LocalDateTime d){ this.transactionDate = d;     }

    // ── Business Helper: Is this borrow overdue? ─────────────
    /**
     * Returns true if this is a BORROW transaction AND
     * today's date has passed the due date.
     * Used by TransactionService to calculate fines.
     */
    public boolean isOverdue() {
        if (transactionType != TransactionType.BORROW || dueDate == null) {
            return false;
        }
        return LocalDate.now().isAfter(dueDate);
    }

    /**
     * Returns number of days overdue (0 if not overdue).
     */
    public long getDaysOverdue() {
        if (!isOverdue()) return 0;
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    // ── toString: formatted for console display ───────────────
    @Override
    public String toString() {
        String dueDateStr = (dueDate != null) ? dueDate.format(D_FMT) : "N/A";
        String title = (bookTitle != null) ? bookTitle : "Book#" + bookId;
        String uname = (userName  != null) ? userName  : "User#" + userId;

        return String.format(
            "| %-4d | %-8s | %-30s | %-18s | %-12s | %-10s |",
            transactionId,
            transactionType.name(),
            title,
            uname,
            transactionDate.format(DT_FMT),
            dueDateStr
        );
    }
}
