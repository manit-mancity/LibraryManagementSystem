package service;

import dao.BookDAO;
import dao.BookDAOImpl;
import dao.TransactionDAO;
import dao.TransactionDAOImpl;
import model.Book;
import model.BookTransaction;
import model.BookTransaction.TransactionType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * ============================================================
 *  CLASS: TransactionService  (Business Logic / Service Layer)
 * ============================================================
 *  Handles all borrow and return logic, including:
 *  → Enforcing borrowing rules (max books, availability check)
 *  → Setting due dates automatically
 *  → Calculating overdue fines
 *  → Filtering history for display
 *
 *  Business Rules encoded here (NOT in DAO, NOT in UI):
 *  ─────────────────────────────────────────────────────────
 *  1. A book must be available before it can be borrowed.
 *  2. A member can borrow a maximum of MAX_BORROW_LIMIT books.
 *  3. Loan period is LOAN_DAYS (default: 14 days).
 *  4. Fine = FINE_PER_DAY × days overdue.
 *  5. Only the borrower (or a librarian) can return a book.
 * ============================================================
 */
public class TransactionService {

    // ── Business Rule Constants ───────────────────────────────
    private static final int    MAX_BORROW_LIMIT = 5;     // Max books a member can hold
    private static final int    LOAN_DAYS        = 14;    // Default loan period (days)
    private static final double FINE_PER_DAY     = 2.00;  // ₹2 per overdue day

    // ── Dependencies (injected via constructor pattern) ───────
    private final TransactionDAO transactionDAO;
    private final BookDAO        bookDAO;

    public TransactionService() {
        this.transactionDAO = new TransactionDAOImpl();
        this.bookDAO        = new BookDAOImpl();
    }

    // ══════════════════════════════════════════════════════════
    //  BORROW A BOOK
    //  Returns null on success, or an error message string.
    // ══════════════════════════════════════════════════════════
    /**
     * Validates all borrow pre-conditions, then records the loan.
     *
     * @param bookId  The book to borrow
     * @param userId  The member borrowing it
     * @return null = success, String = error message to show user
     */
    public String borrowBook(int bookId, int userId) {

        // ── Rule 1: Does the book exist? ──────────────────────
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            return "Book with ID " + bookId + " does not exist.";
        }

        // ── Rule 2: Is the book currently available? ──────────
        if (!book.isAvailable()) {
            // Look up who has it and when it's due back
            BookTransaction activeBorrow = transactionDAO.getActiveBorrow(bookId);
            if (activeBorrow != null && activeBorrow.getDueDate() != null) {
                return "'" + book.getTitle() + "' is currently borrowed. "
                     + "Due back: " + activeBorrow.getDueDate();
            }
            return "'" + book.getTitle() + "' is not currently available.";
        }

        // ── Rule 3: Borrow limit check ────────────────────────
        int currentlyBorrowed = transactionDAO.countActiveBorrowsByUser(userId);
        if (currentlyBorrowed >= MAX_BORROW_LIMIT) {
            return "Borrow limit reached (" + MAX_BORROW_LIMIT + " books maximum). "
                 + "Please return a book before borrowing another.";
        }

        // ── All checks passed — create the transaction ────────
        LocalDate dueDate = LocalDate.now().plusDays(LOAN_DAYS);

        BookTransaction tx = new BookTransaction(
            bookId, userId,
            TransactionType.BORROW,
            dueDate
        );

        boolean saved = transactionDAO.borrowBook(tx);
        if (saved) {
            return null;  // null = success
        }
        return "Failed to record borrow. Please try again.";
    }

    // ══════════════════════════════════════════════════════════
    //  RETURN A BOOK
    // ══════════════════════════════════════════════════════════
    /**
     * Validates return pre-conditions, then records the return.
     * Returns a result message (success + fine info, or error).
     *
     * @param bookId  Book being returned
     * @param userId  User returning it (used for overdue check)
     * @return A descriptive result message (never null)
     */
    public String returnBook(int bookId, int userId) {

        // ── Check: does the book exist? ───────────────────────
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            return "Book with ID " + bookId + " does not exist.";
        }

        // ── Check: is it actually borrowed right now? ─────────
        if (book.isAvailable()) {
            return "'" + book.getTitle() + "' is not currently borrowed — "
                 + "nothing to return.";
        }

        // ── Fetch the active borrow to check for overdue ──────
        BookTransaction activeBorrow = transactionDAO.getActiveBorrow(bookId);

        // ── Record the return ─────────────────────────────────
        boolean saved = transactionDAO.returnBook(bookId, userId);
        if (!saved) {
            return "Failed to record return. Please try again.";
        }

        // ── Calculate fine if overdue ─────────────────────────
        if (activeBorrow != null && activeBorrow.isOverdue()) {
            long   daysLate = activeBorrow.getDaysOverdue();
            double fine     = daysLate * FINE_PER_DAY;
            return String.format(
                "✅  Book returned successfully.\n"
              + "  ⚠️   OVERDUE by %d day(s). Fine: ₹%.2f\n"
              + "  Please pay your fine at the front desk.",
              daysLate, fine
            );
        }

        return "✅  '" + book.getTitle() + "' returned successfully. Thank you!";
    }

    // ══════════════════════════════════════════════════════════
    //  HISTORY QUERIES
    // ══════════════════════════════════════════════════════════

    /** Full transaction history (all users, all books). */
    public ArrayList<BookTransaction> getAllHistory() {
        return transactionDAO.getAllTransactions();
    }

    /** History for a single user (their personal borrow/return log). */
    public ArrayList<BookTransaction> getMyHistory(int userId) {
        return transactionDAO.getTransactionsByUser(userId);
    }

    /** History for a specific book (who borrowed it and when). */
    public ArrayList<BookTransaction> getBookHistory(int bookId) {
        return transactionDAO.getTransactionsByBook(bookId);
    }

    // ══════════════════════════════════════════════════════════
    //  OVERDUE REPORT
    //  Returns only BORROW transactions that are past their due date.
    // ══════════════════════════════════════════════════════════
    /**
     * Scans all active borrow records and returns the ones that
     * are overdue.  Uses Java Streams for filtering.
     *
     * Demonstrates Java 8+ Streams + Lambda (modern Java feature).
     */
    public ArrayList<BookTransaction> getOverdueBorrows() {
        ArrayList<BookTransaction> all = transactionDAO.getAllTransactions();

        // Stream API: filter the list to only overdue BORROW records
        return all.stream()
            .filter(t -> t.getTransactionType() == TransactionType.BORROW)
            .filter(BookTransaction::isOverdue)    // method reference
            .collect(Collectors.toCollection(ArrayList::new));
    }

    // ══════════════════════════════════════════════════════════
    //  FINE CALCULATOR (standalone utility)
    // ══════════════════════════════════════════════════════════
    /**
     * Given an active borrow transaction, returns the fine amount.
     * Returns 0.0 if the book is not overdue.
     */
    public double calculateFine(BookTransaction borrow) {
        if (borrow == null || !borrow.isOverdue()) return 0.0;
        return borrow.getDaysOverdue() * FINE_PER_DAY;
    }

    // ── Getters for constants (so UI can display them) ────────
    public int    getLoanDays()       { return LOAN_DAYS;       }
    public int    getMaxBorrowLimit() { return MAX_BORROW_LIMIT; }
    public double getFinePerDay()     { return FINE_PER_DAY;    }
}
