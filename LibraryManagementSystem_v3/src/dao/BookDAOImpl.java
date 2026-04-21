package dao;

import model.Book;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;

/**
 * ============================================================
 *  CLASS: BookDAOImpl  (Data Access Layer)
 * ============================================================
 *  Provides JDBC implementations for every method in BookDAO.
 *
 *  OOP Concepts Demonstrated:
 *  → ABSTRACTION (implements interface): Fulfils the BookDAO
 *    contract with real SQL logic.
 *  → ENCAPSULATION: Each method is self-contained with its own
 *    try-catch block and resource management.
 *
 *  JDBC Key Points:
 *  → PreparedStatement prevents SQL injection attacks.
 *  → ResultSet is used to read rows returned by SELECT queries.
 *  → All resources (Connection, Statement) are closed after use.
 * ============================================================
 */
public class BookDAOImpl implements BookDAO {

    // ── Helper: map a ResultSet row → Book object ─────────────
    /**
     * Reads the current row of a ResultSet and builds a Book.
     * Centralised here so every method reuses the same mapping.
     */
    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("book_id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("genre"),
            rs.getInt("year_published"),
            rs.getBoolean("is_available")
        );
    }

    // ──────────────────────────────────────────────────────────
    //  ADD BOOK
    // ──────────────────────────────────────────────────────────
    /**
     * Inserts a new book row into the 'books' table.
     * Uses PreparedStatement with ? placeholders for safety.
     */
    @Override
    public boolean addBook(Book book) {
        // SQL with placeholders — values filled in below
        String sql = "INSERT INTO books (title, author, genre, year_published, is_available) "
                   + "VALUES (?, ?, ?, ?, ?)";

        // try-with-resources: auto-closes Connection + PreparedStatement
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Bind values to each ? placeholder (1-indexed)
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getGenre());
            ps.setInt(4,    book.getYearPublished());
            ps.setBoolean(5, book.isAvailable());

            // executeUpdate() returns number of rows affected
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;  // true = success

        } catch (SQLException e) {
            System.out.println("[DB ERROR] addBook: " + e.getMessage());
            return false;
        }
    }

    // ──────────────────────────────────────────────────────────
    //  GET ALL BOOKS
    // ──────────────────────────────────────────────────────────
    /**
     * Fetches every row from the 'books' table.
     * Stores them in an ArrayList<Book> (Collection usage).
     */
    @Override
    public ArrayList<Book> getAllBooks() {
        ArrayList<Book> books = new ArrayList<>();  // ← Collection used here
        String sql = "SELECT * FROM books ORDER BY book_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {         // Execute SELECT

            // Iterate over every row in the result set
            while (rs.next()) {
                books.add(mapRow(rs));  // Convert row → Book and add to list
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] getAllBooks: " + e.getMessage());
        }
        return books;  // Empty list if nothing found or error occurred
    }

    // ──────────────────────────────────────────────────────────
    //  GET BOOK BY ID
    // ──────────────────────────────────────────────────────────
    @Override
    public Book getBookById(int bookId) {
        String sql = "SELECT * FROM books WHERE book_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRow(rs);  // Found — return the book
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] getBookById: " + e.getMessage());
        }
        return null;  // Not found
    }

    // ──────────────────────────────────────────────────────────
    //  UPDATE BOOK
    // ──────────────────────────────────────────────────────────
    /**
     * Updates all editable fields for the book matching book_id.
     */
    @Override
    public boolean updateBook(Book book) {
        String sql = "UPDATE books SET title = ?, author = ?, genre = ?, "
                   + "year_published = ?, is_available = ? WHERE book_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1,  book.getTitle());
            ps.setString(2,  book.getAuthor());
            ps.setString(3,  book.getGenre());
            ps.setInt(4,     book.getYearPublished());
            ps.setBoolean(5, book.isAvailable());
            ps.setInt(6,     book.getBookId());   // WHERE clause value

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("[DB ERROR] updateBook: " + e.getMessage());
            return false;
        }
    }

    // ──────────────────────────────────────────────────────────
    //  DELETE BOOK
    // ──────────────────────────────────────────────────────────
    @Override
    public boolean deleteBook(int bookId) {
        String sql = "DELETE FROM books WHERE book_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("[DB ERROR] deleteBook: " + e.getMessage());
            return false;
        }
    }

    // ──────────────────────────────────────────────────────────
    //  SEARCH BY TITLE
    // ──────────────────────────────────────────────────────────
    /**
     * LIKE '%keyword%' performs a partial-match search.
     * e.g., searching "great" matches "The Great Gatsby".
     */
    @Override
    public ArrayList<Book> searchByTitle(String title) {
        ArrayList<Book> results = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Wrap keyword with % wildcards for partial matching
            ps.setString(1, "%" + title + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                results.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] searchByTitle: " + e.getMessage());
        }
        return results;
    }

    // ──────────────────────────────────────────────────────────
    //  SEARCH BY AUTHOR
    // ──────────────────────────────────────────────────────────
    @Override
    public ArrayList<Book> searchByAuthor(String author) {
        ArrayList<Book> results = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE author LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + author + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                results.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] searchByAuthor: " + e.getMessage());
        }
        return results;
    }
}
