package service;

import dao.BookDAO;
import dao.BookDAOImpl;
import dao.TransactionDAO;
import dao.TransactionDAOImpl;
import model.Book;
import model.BookTransaction;
import model.BookTransaction.TransactionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * ============================================================
 *  CLASS: ReportService  (Business Logic / Service Layer)
 * ============================================================
 *  Generates library-wide statistics and summary reports.
 *
 *  OOP & Collection Concepts Demonstrated:
 *  → HashMap<String, Integer>  — genre frequency counting
 *  → HashMap<String, Long>     — most borrowed book tracking
 *  → ArrayList iteration with loops
 *  → String formatting for console-friendly output
 *
 *  This class is a good example of the Single Responsibility
 *  Principle (SRP): it does ONLY reporting, nothing else.
 * ============================================================
 */
public class ReportService {

    private final BookDAO        bookDAO;
    private final TransactionDAO transactionDAO;

    public ReportService() {
        this.bookDAO        = new BookDAOImpl();
        this.transactionDAO = new TransactionDAOImpl();
    }

    // ══════════════════════════════════════════════════════════
    //  SUMMARY REPORT
    //  Returns a multi-line String formatted for console output.
    // ══════════════════════════════════════════════════════════
    /**
     * Generates a dashboard-style summary of key library stats.
     * Demonstrates reading from both tables and combining data.
     */
    public String generateSummaryReport() {
        ArrayList<Book>            allBooks = bookDAO.getAllBooks();
        ArrayList<BookTransaction> allTx    = transactionDAO.getAllTransactions();

        // ── Compute statistics ────────────────────────────────
        long totalBooks     = allBooks.size();
        long availableBooks = allBooks.stream().filter(Book::isAvailable).count();
        long borrowedBooks  = totalBooks - availableBooks;

        long totalBorrows   = allTx.stream()
                                   .filter(t -> t.getTransactionType() == TransactionType.BORROW)
                                   .count();
        long totalReturns   = allTx.stream()
                                   .filter(t -> t.getTransactionType() == TransactionType.RETURN)
                                   .count();

        // ── Build the report string ───────────────────────────
        StringBuilder sb = new StringBuilder();
        sb.append("\n  ╔══════════════════════════════════════════╗\n");
        sb.append("  ║         📊  LIBRARY SUMMARY REPORT      ║\n");
        sb.append("  ╚══════════════════════════════════════════╝\n");
        sb.append(String.format("  %-28s : %d%n",  "Total Books in Library",   totalBooks));
        sb.append(String.format("  %-28s : %d%n",  "Currently Available",      availableBooks));
        sb.append(String.format("  %-28s : %d%n",  "Currently Borrowed",       borrowedBooks));
        sb.append("  ──────────────────────────────────────────\n");
        sb.append(String.format("  %-28s : %d%n",  "Total Borrow Events",      totalBorrows));
        sb.append(String.format("  %-28s : %d%n",  "Total Return Events",      totalReturns));
        sb.append(String.format("  %-28s : %d%n",  "Outstanding Loans",        totalBorrows - totalReturns));

        return sb.toString();
    }

    // ══════════════════════════════════════════════════════════
    //  GENRE DISTRIBUTION REPORT
    //  Uses HashMap<genre, count> to tally books per genre.
    // ══════════════════════════════════════════════════════════
    /**
     * Demonstrates HashMap usage:
     * Key   = genre name (String)
     * Value = count of books in that genre (Integer)
     */
    public String generateGenreReport() {
        ArrayList<Book> books = bookDAO.getAllBooks();

        // ── Build genre frequency map ─────────────────────────
        HashMap<String, Integer> genreCount = new HashMap<>();

        for (Book book : books) {
            String genre = book.getGenre();
            if (genre == null || genre.isBlank()) genre = "Unknown";

            // getOrDefault: returns 0 if key not yet in map
            genreCount.put(genre, genreCount.getOrDefault(genre, 0) + 1);
        }

        // ── Format the output ─────────────────────────────────
        StringBuilder sb = new StringBuilder();
        sb.append("\n  ── BOOKS BY GENRE ─────────────────────────\n");

        // Find max count for drawing a simple bar chart
        int maxCount = genreCount.values().stream()
                                 .mapToInt(Integer::intValue)
                                 .max()
                                 .orElse(1);

        // Sort by count descending using entrySet
        genreCount.entrySet()
                  .stream()
                  .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                  .forEach(entry -> {
                      String genre = entry.getKey();
                      int    count = entry.getValue();

                      // Build a simple text bar proportional to count
                      int barLen = (int) ((count / (double) maxCount) * 20);
                      String bar = "█".repeat(barLen);

                      sb.append(String.format("  %-14s | %-20s  %d book(s)%n",
                                genre, bar, count));
                  });

        return sb.toString();
    }

    // ══════════════════════════════════════════════════════════
    //  MOST BORROWED BOOKS REPORT
    //  Uses HashMap<bookTitle, borrowCount>
    // ══════════════════════════════════════════════════════════
    /**
     * Finds the most popular books by counting their BORROW events.
     * Returns the top N (default 5).
     */
    public String generateTopBorrowedReport(int topN) {
        ArrayList<BookTransaction> allTx = transactionDAO.getAllTransactions();

        // Count borrows per book title using a HashMap
        HashMap<String, Integer> borrowCount = new HashMap<>();

        for (BookTransaction tx : allTx) {
            if (tx.getTransactionType() == TransactionType.BORROW) {
                String title = tx.getBookTitle();
                if (title == null) title = "Book#" + tx.getBookId();
                borrowCount.put(title, borrowCount.getOrDefault(title, 0) + 1);
            }
        }

        if (borrowCount.isEmpty()) {
            return "\n  No borrow records found yet.\n";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n  ── TOP ").append(topN).append(" MOST BORROWED BOOKS ───────────────\n");
        sb.append(String.format("  %-4s  %-35s  %s%n", "Rank", "Book Title", "Borrows"));
        sb.append("  " + "─".repeat(55) + "\n");

        final int[] rank = {1};  // Array wrapper to use inside lambda

        borrowCount.entrySet()
                   .stream()
                   .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                   .limit(topN)
                   .forEach(entry -> {
                       sb.append(String.format("  %-4d  %-35s  %d%n",
                                 rank[0]++, entry.getKey(), entry.getValue()));
                   });

        return sb.toString();
    }

    // ══════════════════════════════════════════════════════════
    //  OVERDUE REPORT
    // ══════════════════════════════════════════════════════════
    public String generateOverdueReport(TransactionService txService) {
        ArrayList<BookTransaction> overdue = txService.getOverdueBorrows();

        StringBuilder sb = new StringBuilder();
        sb.append("\n  ── OVERDUE BOOKS ──────────────────────────\n");

        if (overdue.isEmpty()) {
            sb.append("  ✅  No overdue books. Great news!\n");
            return sb.toString();
        }

        sb.append(String.format("  %-30s  %-18s  %-10s  %s%n",
                  "Book Title", "Borrower", "Due Date", "Fine (₹)"));
        sb.append("  " + "─".repeat(75) + "\n");

        double totalFines = 0;
        for (BookTransaction bt : overdue) {
            double fine = txService.calculateFine(bt);
            totalFines += fine;
            String dueDate = bt.getDueDate() != null ? bt.getDueDate().toString() : "N/A";
            String title   = bt.getBookTitle()  != null ? bt.getBookTitle()  : "Book#" + bt.getBookId();
            String user    = bt.getUserName()   != null ? bt.getUserName()   : "User#" + bt.getUserId();

            sb.append(String.format("  %-30s  %-18s  %-10s  %.2f%n",
                      title, user, dueDate, fine));
        }

        sb.append("  " + "─".repeat(75) + "\n");
        sb.append(String.format("  Total outstanding fines: ₹%.2f%n", totalFines));

        return sb.toString();
    }
}
