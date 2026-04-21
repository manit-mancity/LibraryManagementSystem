package ui;

import dao.TransactionDAOImpl;
import model.Book;
import model.BookTransaction;
import model.User;
import service.AuthService;
import service.BookService;
import service.ReportService;
import service.TransactionService;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * ============================================================
 *  CLASS: LibraryMenu  (Presentation / UI Layer)  — v2
 * ============================================================
 *  Full console-based menu system.
 *
 *  BOOK MANAGEMENT   (1–6)  → Librarian-only for write ops
 *  BORROW / RETURN   (7–9)  → All logged-in users
 *  REPORTS           (10–12)→ Librarian only
 *  EXIT              (0)
 *
 *  Design rule: This class handles ONLY user I/O.
 *  All business logic lives in Service classes.
 * ============================================================
 */
public class LibraryMenu {

    private final BookService        bookService;
    private final AuthService        authService;
    private final TransactionService txService;
    private final ReportService      reportService;
    private final Scanner            scanner;

    public LibraryMenu() {
        this.bookService   = new BookService();
        this.authService   = new AuthService();
        this.txService     = new TransactionService();
        this.reportService = new ReportService();
        this.scanner       = new Scanner(System.in);
    }

    // ══════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ══════════════════════════════════════════════════════════
    public void start() {
        printBanner();

        // Login loop — keep asking until credentials are correct
        while (!loginScreen()) {
            System.out.println("  ❌  Invalid email or password. Try again.\n");
        }

        // Main menu loop
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("  Enter your choice: ");
            switch (choice) {
                case 1  -> handleAddBook();
                case 2  -> handleViewAllBooks();
                case 3  -> handleUpdateBook();
                case 4  -> handleDeleteBook();
                case 5  -> handleSearchBook();
                case 6  -> handleViewByGenre();
                case 7  -> handleBorrowBook();
                case 8  -> handleReturnBook();
                case 9  -> handleMyHistory();
                case 10 -> handleSummaryReport();
                case 11 -> handleOverdueReport();
                case 12 -> handleTopBorrowedReport();
                case 0  -> {
                    authService.logout();
                    System.out.println("\n  👋  Logged out. Goodbye!\n");
                    running = false;
                }
                default -> System.out.println("\n  ⚠️   Invalid option. Enter 0–12.\n");
            }
        }
        scanner.close();
    }

    // ══════════════════════════════════════════════════════════
    //  LOGIN SCREEN
    // ══════════════════════════════════════════════════════════
    private boolean loginScreen() {
        System.out.println("  ╔══════════════════════════════════╗");
        System.out.println("  ║          LIBRARY LOGIN           ║");
        System.out.println("  ╚══════════════════════════════════╝");
        System.out.print("  Email    : ");
        String email = scanner.nextLine().trim();
        System.out.print("  Password : ");
        String password = scanner.nextLine().trim();

        boolean ok = authService.login(email, password);
        if (ok) {
            User u = authService.getCurrentUser();
            System.out.println("\n  ✅  Welcome, " + u.getName()
                             + "!  [" + u.getRole() + "]\n");
        }
        return ok;
    }

    // ══════════════════════════════════════════════════════════
    //  MAIN MENU
    // ══════════════════════════════════════════════════════════
    private void printMainMenu() {
        boolean lib = authService.isLibrarian();
        String lk = lib ? "✅" : "🔒";     // lock icon for Members
        System.out.println();
        System.out.println("  ┌────────────────────────────────────────────┐");
        System.out.printf ("  │  👤 %-42s│%n",
                authService.getCurrentUser().getName()
                + "  [" + authService.getCurrentUser().getRole() + "]");
        System.out.println("  ├────────────────────────────────────────────┤");
        System.out.println("  │  ── BOOK MANAGEMENT ──────────────────     │");
        System.out.println("  │   1. Add Book              " + lk + "              │");
        System.out.println("  │   2. View All Books                        │");
        System.out.println("  │   3. Update Book           " + lk + "              │");
        System.out.println("  │   4. Delete Book           " + lk + "              │");
        System.out.println("  │   5. Search Book                           │");
        System.out.println("  │   6. View Books by Genre                   │");
        System.out.println("  ├────────────────────────────────────────────┤");
        System.out.println("  │  ── BORROW / RETURN ──────────────────     │");
        System.out.println("  │   7. Borrow a Book                         │");
        System.out.println("  │   8. Return a Book                         │");
        System.out.println("  │   9. My Borrow History                     │");
        System.out.println("  ├────────────────────────────────────────────┤");
        System.out.println("  │  ── REPORTS ──────────────────────────     │");
        System.out.println("  │  10. Library Summary       " + lk + "              │");
        System.out.println("  │  11. Overdue Books         " + lk + "              │");
        System.out.println("  │  12. Most Borrowed Books   " + lk + "              │");
        System.out.println("  ├────────────────────────────────────────────┤");
        System.out.println("  │   0. Logout / Exit                         │");
        System.out.println("  └────────────────────────────────────────────┘");
    }

    // ══════════════════════════════════════════════════════════
    //  1. ADD BOOK
    // ══════════════════════════════════════════════════════════
    private void handleAddBook() {
        if (!authService.isLibrarian()) { printAccessDenied(); return; }

        System.out.println("\n  ── ADD NEW BOOK ─────────────────────────");
        System.out.print("  Title          : ");  String title  = scanner.nextLine().trim();
        System.out.print("  Author         : ");  String author = scanner.nextLine().trim();
        System.out.print("  Genre          : ");  String genre  = scanner.nextLine().trim();
        int year = readInt("  Year Published : ");
        System.out.print("  Available? (y/n): ");
        boolean avail = scanner.nextLine().trim().equalsIgnoreCase("y");

        printResult(bookService.addBook(title, author, genre, year, avail),
                    "Book added successfully!");
    }

    // ══════════════════════════════════════════════════════════
    //  2. VIEW ALL BOOKS
    // ══════════════════════════════════════════════════════════
    private void handleViewAllBooks() {
        System.out.println("\n  ── ALL BOOKS ────────────────────────────");
        ArrayList<Book> books = bookService.getAllBooks();
        if (books.isEmpty()) { System.out.println("  No books found.\n"); return; }

        printBookTableHeader();
        books.forEach(b -> System.out.println("  " + b));
        printTableFooter();
        System.out.println("  Total: " + books.size() + " book(s)\n");
    }

    // ══════════════════════════════════════════════════════════
    //  3. UPDATE BOOK
    // ══════════════════════════════════════════════════════════
    private void handleUpdateBook() {
        if (!authService.isLibrarian()) { printAccessDenied(); return; }

        System.out.println("\n  ── UPDATE BOOK ──────────────────────────");
        int bookId = readInt("  Enter Book ID to update: ");

        Book existing = bookService.getBookById(bookId);
        if (existing == null) {
            System.out.println("  ❌  Book ID " + bookId + " not found.\n"); return;
        }

        System.out.println("  Current: " + existing);
        System.out.println("  (Press ENTER to keep current value)\n");

        System.out.print("  New Title   [" + existing.getTitle()  + "]: ");
        String title = scanner.nextLine().trim();
        if (title.isEmpty()) title = existing.getTitle();

        System.out.print("  New Author  [" + existing.getAuthor() + "]: ");
        String author = scanner.nextLine().trim();
        if (author.isEmpty()) author = existing.getAuthor();

        System.out.print("  New Genre   [" + existing.getGenre()  + "]: ");
        String genre = scanner.nextLine().trim();
        if (genre.isEmpty()) genre = existing.getGenre();

        System.out.print("  New Year    [" + existing.getYearPublished() + "]: ");
        String ys = scanner.nextLine().trim();
        int year = ys.isEmpty() ? existing.getYearPublished() : Integer.parseInt(ys);

        System.out.print("  Available?  [" + (existing.isAvailable() ? "y" : "n") + "]: ");
        String as = scanner.nextLine().trim();
        boolean avail = as.isEmpty() ? existing.isAvailable() : as.equalsIgnoreCase("y");

        printResult(bookService.updateBook(bookId, title, author, genre, year, avail),
                    "Book updated successfully!");
    }

    // ══════════════════════════════════════════════════════════
    //  4. DELETE BOOK
    // ══════════════════════════════════════════════════════════
    private void handleDeleteBook() {
        if (!authService.isLibrarian()) { printAccessDenied(); return; }

        System.out.println("\n  ── DELETE BOOK ──────────────────────────");
        int bookId = readInt("  Enter Book ID to delete: ");

        Book book = bookService.getBookById(bookId);
        if (book == null) {
            System.out.println("  ❌  Book ID " + bookId + " not found.\n"); return;
        }

        System.out.println("  Found: " + book);
        System.out.print("  Confirm delete? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("  Deletion cancelled.\n"); return;
        }
        printResult(bookService.deleteBook(bookId), "Book deleted successfully!");
    }

    // ══════════════════════════════════════════════════════════
    //  5. SEARCH BOOK
    // ══════════════════════════════════════════════════════════
    private void handleSearchBook() {
        System.out.println("\n  ── SEARCH BOOKS ─────────────────────────");
        System.out.println("  1. By Title    2. By Author");
        int choice = readInt("  Choice: ");

        ArrayList<Book> results;
        if (choice == 2) {
            System.out.print("  Author name: ");
            results = bookService.searchBooks(scanner.nextLine().trim(), "author");
        } else {
            System.out.print("  Title keyword: ");
            results = bookService.searchBooks(scanner.nextLine().trim());
        }

        if (results.isEmpty()) {
            System.out.println("  No matching books found.\n");
        } else {
            System.out.println("  Found " + results.size() + " result(s):");
            printBookTableHeader();
            results.forEach(b -> System.out.println("  " + b));
            printTableFooter();
            System.out.println();
        }
    }

    // ══════════════════════════════════════════════════════════
    //  6. VIEW BY GENRE
    // ══════════════════════════════════════════════════════════
    private void handleViewByGenre() {
        System.out.println("\n  ── BOOKS BY GENRE ───────────────────────");
        var genreMap = bookService.groupBooksByGenre();
        if (genreMap.isEmpty()) { System.out.println("  No books found.\n"); return; }

        for (String genre : genreMap.keySet()) {
            System.out.println("\n  📚  " + genre + "  (" + genreMap.get(genre).size() + ")");
            printBookTableHeader();
            genreMap.get(genre).forEach(b -> System.out.println("  " + b));
            printTableFooter();
        }
        System.out.println();
    }

    // ══════════════════════════════════════════════════════════
    //  7. BORROW A BOOK
    // ══════════════════════════════════════════════════════════
    private void handleBorrowBook() {
        System.out.println("\n  ── BORROW A BOOK ────────────────────────");
        System.out.println("  Loan period: " + txService.getLoanDays()
                         + " days  |  Max per member: " + txService.getMaxBorrowLimit());

        // List available books for easy reference
        System.out.println("\n  Available books:");
        ArrayList<Book> available = new ArrayList<>();
        bookService.getAllBooks().stream()
                   .filter(Book::isAvailable)
                   .forEach(b -> {
                       available.add(b);
                       System.out.printf("    ID %-4d  %s  —  %s%n",
                               b.getBookId(), b.getTitle(), b.getAuthor());
                   });

        if (available.isEmpty()) {
            System.out.println("  No books currently available.\n"); return;
        }

        int bookId = readInt("\n  Enter Book ID to borrow: ");
        int userId = authService.getCurrentUser().getUserId();

        String error = txService.borrowBook(bookId, userId);
        if (error == null) {
            System.out.println("  ✅  Borrowed successfully!");
            System.out.println("  Due date: "
                + java.time.LocalDate.now().plusDays(txService.getLoanDays()) + "\n");
        } else {
            System.out.println("  ❌  " + error + "\n");
        }
    }

    // ══════════════════════════════════════════════════════════
    //  8. RETURN A BOOK
    // ══════════════════════════════════════════════════════════
    private void handleReturnBook() {
        System.out.println("\n  ── RETURN A BOOK ────────────────────────");
        int userId = authService.getCurrentUser().getUserId();

        // Show books currently borrowed by this user
        System.out.println("  Your active loans:");
        boolean hasLoans = false;
        for (Book b : bookService.getAllBooks()) {
            if (!b.isAvailable()) {
                BookTransaction active =
                    new TransactionDAOImpl().getActiveBorrow(b.getBookId());
                if (active != null && active.getUserId() == userId) {
                    String due = active.getDueDate() != null
                               ? active.getDueDate().toString() : "N/A";
                    System.out.printf("    ID %-4d  %-35s  Due: %s%s%n",
                        b.getBookId(), b.getTitle(), due,
                        active.isOverdue() ? "  ⚠️ OVERDUE" : "");
                    hasLoans = true;
                }
            }
        }

        if (!hasLoans) {
            System.out.println("  You have no active loans.\n"); return;
        }

        int bookId = readInt("\n  Enter Book ID to return: ");
        String result = txService.returnBook(bookId, userId);
        System.out.println("  " + result + "\n");
    }

    // ══════════════════════════════════════════════════════════
    //  9. MY HISTORY
    // ══════════════════════════════════════════════════════════
    private void handleMyHistory() {
        System.out.println("\n  ── MY BORROW HISTORY ────────────────────");
        int userId = authService.getCurrentUser().getUserId();
        ArrayList<BookTransaction> history = txService.getMyHistory(userId);

        if (history.isEmpty()) {
            System.out.println("  No transactions on your account.\n"); return;
        }
        printTransactionTableHeader();
        history.forEach(tx -> System.out.println("  " + tx));
        printTableFooter();
        System.out.printf("  Total: %d transaction(s)%n%n", history.size());
    }

    // ══════════════════════════════════════════════════════════
    //  10–12. REPORTS
    // ══════════════════════════════════════════════════════════
    private void handleSummaryReport() {
        if (!authService.isLibrarian()) { printAccessDenied(); return; }
        System.out.println(reportService.generateSummaryReport());
    }

    private void handleOverdueReport() {
        if (!authService.isLibrarian()) { printAccessDenied(); return; }
        System.out.println(reportService.generateOverdueReport(txService));
    }

    private void handleTopBorrowedReport() {
        if (!authService.isLibrarian()) { printAccessDenied(); return; }
        System.out.println(reportService.generateTopBorrowedReport(5));
        System.out.println(reportService.generateGenreReport());
    }

    // ══════════════════════════════════════════════════════════
    //  DISPLAY HELPERS
    // ══════════════════════════════════════════════════════════

    private void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║      📖  LIBRARY MANAGEMENT SYSTEM  v2.0  📖        ║");
        System.out.println("  ║      Java OOP + JDBC + MySQL  |  University Project  ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void printBookTableHeader() {
        String div = "  +-" + "-".repeat(4) + "-+-" + "-".repeat(35) + "-+-"
                   + "-".repeat(22) + "-+-" + "-".repeat(12) + "-+-"
                   + "-".repeat(4)  + "-+-" + "-".repeat(10) + "-+";
        System.out.println(div);
        System.out.printf("  | %-4s | %-35s | %-22s | %-12s | %-4s | %-10s |%n",
                          "ID", "TITLE", "AUTHOR", "GENRE", "YEAR", "STATUS");
        System.out.println(div);
    }

    private void printTransactionTableHeader() {
        String div = "  +-" + "-".repeat(4) + "-+-" + "-".repeat(8) + "-+-"
                   + "-".repeat(30) + "-+-" + "-".repeat(18) + "-+-"
                   + "-".repeat(15) + "-+-" + "-".repeat(12) + "-+";
        System.out.println(div);
        System.out.printf("  | %-4s | %-8s | %-30s | %-18s | %-15s | %-12s |%n",
                          "ID", "TYPE", "BOOK TITLE", "USER", "TX DATE", "DUE DATE");
        System.out.println(div);
    }

    private void printTableFooter() {
        System.out.println("  +" + "-".repeat(104) + "+");
    }

    private void printAccessDenied() {
        System.out.println("\n  🚫  Access Denied: Librarians only.\n");
    }

    private void printResult(String error, String successMessage) {
        if (error == null) {
            System.out.println("  ✅  " + successMessage + "\n");
        } else {
            System.out.println("  ❌  Error: " + error + "\n");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("  ⚠️   Please enter a valid number.");
            }
        }
    }
}
