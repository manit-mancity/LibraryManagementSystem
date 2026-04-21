package dao;

import model.BookTransaction;
import model.BookTransaction.TransactionType;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * ============================================================
 *  CLASS: TransactionDAOImpl  (Data Access Layer)
 * ============================================================
 *  JDBC implementation of TransactionDAO.
 *
 *  Key technique — TRANSACTION MANAGEMENT:
 *  The borrowBook() and returnBook() methods each update TWO
 *  tables (transactions + books).  We wrap both UPDATE calls
 *  in a single database transaction using:
 *    conn.setAutoCommit(false);   ← disable auto-save
 *    conn.commit();               ← save BOTH together
 *    conn.rollback();             ← undo BOTH if anything fails
 *
 *  This guarantees that the books.is_available flag and the
 *  transactions row are ALWAYS in sync — we never get a state
 *  where one was written but the other wasn't.
 * ============================================================
 */
public class TransactionDAOImpl implements TransactionDAO {

    // ── Helper: build a BookTransaction from a ResultSet row ──
    private BookTransaction mapRow(ResultSet rs) throws SQLException {
        int    id     = rs.getInt("transaction_id");
        int    bookId = rs.getInt("book_id");
        int    userId = rs.getInt("user_id");
        String type   = rs.getString("transaction_type");

        // Convert SQL DATETIME → Java LocalDateTime
        Timestamp ts  = rs.getTimestamp("transaction_date");
        LocalDateTime txDate = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

        // Convert SQL DATE → Java LocalDate (nullable)
        Date sqlDue  = rs.getDate("due_date");
        LocalDate due = (sqlDue != null) ? sqlDue.toLocalDate() : null;

        String notes = rs.getString("notes");

        BookTransaction bt = new BookTransaction(
            id, bookId, userId,
            TransactionType.valueOf(type),
            txDate, due, notes
        );

        // Populate denormalised display fields if the JOIN included them
        try { bt.setBookTitle(rs.getString("title"));    } catch (SQLException ignored) {}
        try { bt.setUserName(rs.getString("name"));      } catch (SQLException ignored) {}

        return bt;
    }

    // ──────────────────────────────────────────────────────────
    //  BORROW BOOK
    //  Two writes in one DB transaction:
    //    1. INSERT into transactions
    //    2. UPDATE books SET is_available = FALSE
    // ──────────────────────────────────────────────────────────
    @Override
    public boolean borrowBook(BookTransaction transaction) {
        String insertSQL = "INSERT INTO transactions "
                         + "(book_id, user_id, transaction_type, due_date, notes) "
                         + "VALUES (?, ?, 'BORROW', ?, ?)";
        String updateSQL = "UPDATE books SET is_available = FALSE WHERE book_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);   // ← Start manual transaction

            // Step 1: Insert the BORROW record
            try (PreparedStatement ps1 = conn.prepareStatement(insertSQL)) {
                ps1.setInt(1, transaction.getBookId());
                ps1.setInt(2, transaction.getUserId());

                LocalDate due = transaction.getDueDate();
                if (due != null) {
                    ps1.setDate(3, Date.valueOf(due));
                } else {
                    ps1.setNull(3, Types.DATE);
                }
                ps1.setString(4, transaction.getNotes() != null ? transaction.getNotes() : "");
                ps1.executeUpdate();
            }

            // Step 2: Mark the book as unavailable
            try (PreparedStatement ps2 = conn.prepareStatement(updateSQL)) {
                ps2.setInt(1, transaction.getBookId());
                ps2.executeUpdate();
            }

            conn.commit();   // ← Commit BOTH writes atomically
            return true;

        } catch (SQLException e) {
            // If anything failed, roll back both writes
            System.out.println("[DB ERROR] borrowBook: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            return false;
        } finally {
            // Always restore auto-commit and close connection
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    // ──────────────────────────────────────────────────────────
    //  RETURN BOOK
    //  Two writes in one DB transaction:
    //    1. INSERT a RETURN record into transactions
    //    2. UPDATE books SET is_available = TRUE
    // ──────────────────────────────────────────────────────────
    @Override
    public boolean returnBook(int bookId, int userId) {
        String insertSQL = "INSERT INTO transactions "
                         + "(book_id, user_id, transaction_type, notes) "
                         + "VALUES (?, ?, 'RETURN', 'Book returned')";
        String updateSQL = "UPDATE books SET is_available = TRUE WHERE book_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Step 1: Record the RETURN event
            try (PreparedStatement ps1 = conn.prepareStatement(insertSQL)) {
                ps1.setInt(1, bookId);
                ps1.setInt(2, userId);
                ps1.executeUpdate();
            }

            // Step 2: Mark book available again
            try (PreparedStatement ps2 = conn.prepareStatement(updateSQL)) {
                ps2.setInt(1, bookId);
                ps2.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("[DB ERROR] returnBook: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }

    // ──────────────────────────────────────────────────────────
    //  GET ALL TRANSACTIONS  (with JOIN for book title + user name)
    // ──────────────────────────────────────────────────────────
    @Override
    public ArrayList<BookTransaction> getAllTransactions() {
        ArrayList<BookTransaction> list = new ArrayList<>();

        // JOIN both tables so we get human-readable names, not just IDs
        String sql = "SELECT t.*, b.title, u.name "
                   + "FROM transactions t "
                   + "JOIN books b ON t.book_id = b.book_id "
                   + "JOIN users u ON t.user_id  = u.user_id "
                   + "ORDER BY t.transaction_date DESC";   // Newest first

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] getAllTransactions: " + e.getMessage());
        }
        return list;
    }

    // ──────────────────────────────────────────────────────────
    //  GET TRANSACTIONS BY USER
    // ──────────────────────────────────────────────────────────
    @Override
    public ArrayList<BookTransaction> getTransactionsByUser(int userId) {
        ArrayList<BookTransaction> list = new ArrayList<>();
        String sql = "SELECT t.*, b.title, u.name "
                   + "FROM transactions t "
                   + "JOIN books b ON t.book_id = b.book_id "
                   + "JOIN users u ON t.user_id  = u.user_id "
                   + "WHERE t.user_id = ? "
                   + "ORDER BY t.transaction_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] getTransactionsByUser: " + e.getMessage());
        }
        return list;
    }

    // ──────────────────────────────────────────────────────────
    //  GET TRANSACTIONS BY BOOK
    // ──────────────────────────────────────────────────────────
    @Override
    public ArrayList<BookTransaction> getTransactionsByBook(int bookId) {
        ArrayList<BookTransaction> list = new ArrayList<>();
        String sql = "SELECT t.*, b.title, u.name "
                   + "FROM transactions t "
                   + "JOIN books b ON t.book_id = b.book_id "
                   + "JOIN users u ON t.user_id  = u.user_id "
                   + "WHERE t.book_id = ? "
                   + "ORDER BY t.transaction_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] getTransactionsByBook: " + e.getMessage());
        }
        return list;
    }

    // ──────────────────────────────────────────────────────────
    //  GET ACTIVE BORROW  (find the open loan for a given book)
    //
    //  Logic: find the most recent BORROW for this book that
    //  has no matching RETURN transaction after it.
    //  We detect this with a subquery that checks whether a
    //  RETURN exists for the same book after the borrow date.
    // ──────────────────────────────────────────────────────────
    @Override
    public BookTransaction getActiveBorrow(int bookId) {
        String sql =
            "SELECT t.*, b.title, u.name "
          + "FROM transactions t "
          + "JOIN books b ON t.book_id = b.book_id "
          + "JOIN users u ON t.user_id  = u.user_id "
          + "WHERE t.book_id = ? AND t.transaction_type = 'BORROW' "
          + "AND NOT EXISTS ( "
          + "    SELECT 1 FROM transactions t2 "
          + "    WHERE t2.book_id = t.book_id "
          + "      AND t2.transaction_type = 'RETURN' "
          + "      AND t2.transaction_date > t.transaction_date "
          + ") "
          + "ORDER BY t.transaction_date DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return mapRow(rs);
            }

        } catch (SQLException e) {
            System.out.println("[DB ERROR] getActiveBorrow: " + e.getMessage());
        }
        return null;
    }

    // ──────────────────────────────────────────────────────────
    //  COUNT ACTIVE BORROWS BY USER
    // ──────────────────────────────────────────────────────────
    @Override
    public int countActiveBorrowsByUser(int userId) {
        // Count BORROW records that have no matching subsequent RETURN
        String sql =
            "SELECT COUNT(*) FROM transactions t "
          + "WHERE t.user_id = ? AND t.transaction_type = 'BORROW' "
          + "AND NOT EXISTS ( "
          + "    SELECT 1 FROM transactions t2 "
          + "    WHERE t2.book_id = t.book_id "
          + "      AND t2.user_id = t.user_id "
          + "      AND t2.transaction_type = 'RETURN' "
          + "      AND t2.transaction_date > t.transaction_date "
          + ")";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            System.out.println("[DB ERROR] countActiveBorrowsByUser: " + e.getMessage());
        }
        return 0;
    }
}
