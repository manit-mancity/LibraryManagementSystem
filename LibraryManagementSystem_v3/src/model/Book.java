package model;

/**
 * ============================================================
 *  CLASS: Book  (Model Layer)
 * ============================================================
 *  Represents a single book in the library.
 *
 *  OOP Concepts Demonstrated:
 *  → ENCAPSULATION: All fields are private. Access is only
 *    possible through public getters and setters.
 *  → This class maps directly to the 'books' table in MySQL.
 * ============================================================
 */
public class Book {

    // ── Private fields (Encapsulation) ───────────────────────
    private int     bookId;         // Primary key from DB
    private String  title;          // Book title
    private String  author;         // Author's name
    private String  genre;          // Genre (Fiction, Science, etc.)
    private int     yearPublished;  // Year the book was published
    private boolean isAvailable;    // True = available, False = borrowed

    // ── Constructor (used when creating a new Book object) ───
    /**
     * Full constructor — used when loading data FROM the database.
     */
    public Book(int bookId, String title, String author,
                String genre, int yearPublished, boolean isAvailable) {
        this.bookId        = bookId;
        this.title         = title;
        this.author        = author;
        this.genre         = genre;
        this.yearPublished = yearPublished;
        this.isAvailable   = isAvailable;
    }

    /**
     * Partial constructor — used when ADDING a new book (no ID yet;
     * MySQL will auto-generate it).
     */
    public Book(String title, String author, String genre,
                int yearPublished, boolean isAvailable) {
        this.title         = title;
        this.author        = author;
        this.genre         = genre;
        this.yearPublished = yearPublished;
        this.isAvailable   = isAvailable;
    }

    // ── Getters (read-only access to private fields) ─────────

    public int     getBookId()       { return bookId;        }
    public String  getTitle()        { return title;         }
    public String  getAuthor()       { return author;        }
    public String  getGenre()        { return genre;         }
    public int     getYearPublished(){ return yearPublished; }
    public boolean isAvailable()     { return isAvailable;   }

    // ── Setters (controlled modification of private fields) ──

    public void setBookId(int bookId)             { this.bookId        = bookId;        }
    public void setTitle(String title)            { this.title         = title;         }
    public void setAuthor(String author)          { this.author        = author;        }
    public void setGenre(String genre)            { this.genre         = genre;         }
    public void setYearPublished(int year)        { this.yearPublished = year;          }
    public void setAvailable(boolean available)   { this.isAvailable   = available;     }

    // ── toString: Pretty-print a Book object ─────────────────
    /**
     * Returns a formatted string representation of the book.
     * Used when displaying books in the console menu.
     */
    @Override
    public String toString() {
        return String.format(
            "| %-4d | %-35s | %-22s | %-12s | %-4d | %-10s |",
            bookId,
            title,
            author,
            genre,
            yearPublished,
            isAvailable ? "Available" : "Borrowed"
        );
    }
}
