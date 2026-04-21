package dao;

import model.BookTransaction;
import java.util.ArrayList;

/**
 * ============================================================
 *  INTERFACE: TransactionDAO  (Data Access Layer)
 * ============================================================
 *  Defines the contract for all transaction-related DB work.
 *
 *  OOP Concept: ABSTRACTION via Interface
 *  The service layer depends only on this interface, not on
 *  the concrete JDBC implementation. This means you could
 *  swap MySQL for PostgreSQL by writing a new Impl class
 *  without touching any other code.
 * ============================================================
 */
public interface TransactionDAO {

    /**
     * Insert a new BORROW transaction and mark book as unavailable.
     * @param transaction  The populated transaction to save.
     * @return true if insert succeeded.
     */
    boolean borrowBook(BookTransaction transaction);

    /**
     * Insert a RETURN transaction and mark book as available again.
     * @param bookId   The book being returned.
     * @param userId   The user returning it.
     * @return true if the return was recorded successfully.
     */
    boolean returnBook(int bookId, int userId);

    /**
     * Fetch the full transaction history (all borrows + returns).
     * Results are ordered newest first.
     */
    ArrayList<BookTransaction> getAllTransactions();

    /**
     * Fetch all transactions for a specific user.
     * @param userId  The user whose history we want.
     */
    ArrayList<BookTransaction> getTransactionsByUser(int userId);

    /**
     * Fetch all transactions involving a specific book.
     * @param bookId  The book to look up.
     */
    ArrayList<BookTransaction> getTransactionsByBook(int bookId);

    /**
     * Find the ACTIVE (unreturned) borrow record for a book.
     * Returns null if the book is not currently borrowed.
     * @param bookId  The book to check.
     */
    BookTransaction getActiveBorrow(int bookId);

    /**
     * Count how many books a specific user currently has borrowed
     * (i.e., BORROW records that have no matching RETURN yet).
     */
    int countActiveBorrowsByUser(int userId);
}
