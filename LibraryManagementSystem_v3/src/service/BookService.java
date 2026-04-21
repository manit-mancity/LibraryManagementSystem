package service;

import dao.BookDAO;
import dao.BookDAOImpl;
import model.Book;
import util.InputValidator;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * ============================================================
 *  CLASS: BookService  (Business Logic / Service Layer)
 * ============================================================
 *  Acts as the middleman between the UI layer and DAO layer.
 *
 *  Responsibilities:
 *  → Input validation (don't send bad data to the DB)
 *  → Business rules (e.g., can't delete a borrowed book)
 *  → Formatting results for the UI
 *
 *  OOP Concepts Demonstrated:
 *  → POLYMORPHISM (Method Overloading): The searchBooks() method
 *    is overloaded — two versions with different parameters.
 *  → COLLECTIONS (HashMap): Demonstrates use of HashMap to
 *    cache/group books by genre.
 *
 *  Why a Service layer?
 *  → The UI should NOT call the DAO directly.
 *  → Keeps concerns separated and code easier to test/modify.
 * ============================================================
 */
public class BookService {

    // The service holds a reference to the DAO (via the interface)
    private final BookDAO bookDAO;

    // ── Constructor ──────────────────────────────────────────
    public BookService() {
        // BookDAOImpl is the concrete class; BookDAO is the interface type
        this.bookDAO = new BookDAOImpl();
    }

    // ──────────────────────────────────────────────────────────
    //  ADD BOOK  (with input validation)
    // ──────────────────────────────────────────────────────────
    /**
     * Validates inputs, then delegates to DAO.
     * Returns an error message string, or null on success.
     */
    public String addBook(String title, String author, String genre,
                          int year, boolean available) {

        // ── Input validation (delegated to InputValidator) ────
        String validationError = InputValidator.validateBookFields(title, author, genre, year);
        if (validationError != null) return validationError;

        // ── Create book object and pass to DAO ────────────────
        Book book = new Book(
            title.trim(), author.trim(),
            (genre == null ? "Unknown" : genre.trim()),
            year, available
        );

        boolean success = bookDAO.addBook(book);
        return success ? null : "Failed to add book. Please try again.";
    }

    // ──────────────────────────────────────────────────────────
    //  GET ALL BOOKS
    // ──────────────────────────────────────────────────────────
    public ArrayList<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }

    // ──────────────────────────────────────────────────────────
    //  GET BOOK BY ID
    // ──────────────────────────────────────────────────────────
    public Book getBookById(int bookId) {
        if (bookId <= 0) return null;
        return bookDAO.getBookById(bookId);
    }

    // ──────────────────────────────────────────────────────────
    //  UPDATE BOOK  (with validation)
    // ──────────────────────────────────────────────────────────
    public String updateBook(int bookId, String title, String author,
                             String genre, int year, boolean available) {

        String validationError = InputValidator.validateBookFields(title, author, genre, year);
        if (validationError != null) return validationError;

        // Check the book actually exists first
        Book existing = bookDAO.getBookById(bookId);
        if (existing == null) {
            return "Book with ID " + bookId + " not found.";
        }

        // Mutate the existing object's fields
        existing.setTitle(title.trim());
        existing.setAuthor(author.trim());
        existing.setGenre(genre == null ? "Unknown" : genre.trim());
        existing.setYearPublished(year);
        existing.setAvailable(available);

        boolean success = bookDAO.updateBook(existing);
        return success ? null : "Failed to update book.";
    }

    // ──────────────────────────────────────────────────────────
    //  DELETE BOOK  (with business rule check)
    // ──────────────────────────────────────────────────────────
    public String deleteBook(int bookId) {
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            return "Book with ID " + bookId + " does not exist.";
        }

        // Business Rule: Cannot delete a book that is currently borrowed
        if (!book.isAvailable()) {
            return "Cannot delete '" + book.getTitle() + "' — it is currently borrowed.";
        }

        boolean success = bookDAO.deleteBook(bookId);
        return success ? null : "Failed to delete book.";
    }

    // ──────────────────────────────────────────────────────────
    //  SEARCH BY TITLE  (Overload 1)
    // ──────────────────────────────────────────────────────────
    /**
     * POLYMORPHISM — Method Overloading:
     * Same method name 'searchBooks' but with different parameters.
     * Java picks the right version at compile time based on arguments.
     */
    public ArrayList<Book> searchBooks(String title) {
        if (title == null || title.trim().isEmpty()) return new ArrayList<>();
        return bookDAO.searchByTitle(title.trim());
    }

    // ──────────────────────────────────────────────────────────
    //  SEARCH BY AUTHOR  (Overload 2)
    // ──────────────────────────────────────────────────────────
    /**
     * Same method name, but with an extra 'searchType' parameter.
     * If searchType is "author", search by author; else by title.
     */
    public ArrayList<Book> searchBooks(String keyword, String searchType) {
        if (keyword == null || keyword.trim().isEmpty()) return new ArrayList<>();
        if ("author".equalsIgnoreCase(searchType)) {
            return bookDAO.searchByAuthor(keyword.trim());
        }
        return bookDAO.searchByTitle(keyword.trim());
    }

    // ──────────────────────────────────────────────────────────
    //  GROUP BY GENRE  (demonstrates HashMap Collection)
    // ──────────────────────────────────────────────────────────
    /**
     * Returns a HashMap<genre, list of books in that genre>.
     * Demonstrates Java Collections: HashMap with ArrayList values.
     */
    public HashMap<String, ArrayList<Book>> groupBooksByGenre() {
        HashMap<String, ArrayList<Book>> genreMap = new HashMap<>();
        ArrayList<Book> allBooks = bookDAO.getAllBooks();

        for (Book book : allBooks) {
            String genre = book.getGenre();
            // If this genre key doesn't exist yet, create a new list for it
            if (!genreMap.containsKey(genre)) {
                genreMap.put(genre, new ArrayList<>());
            }
            // Add the book to the appropriate genre's list
            genreMap.get(genre).add(book);
        }
        return genreMap;
    }
}
