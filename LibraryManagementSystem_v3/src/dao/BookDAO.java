package dao;

import model.Book;
import java.util.ArrayList;

/**
 * ============================================================
 *  INTERFACE: BookDAO  (Data Access Layer)
 * ============================================================
 *  Defines the CONTRACT for all book database operations.
 *
 *  OOP Concepts Demonstrated:
 *  → ABSTRACTION (Interface): This interface declares WHAT
 *    operations exist, but NOT how they work. The actual
 *    implementation lives in BookDAOImpl.java.
 *
 *  Why use an interface?
 *  → It decouples the service layer from JDBC details.
 *  → You could swap MySQL for any other DB by just writing
 *    a new implementation class — no other code changes.
 *
 *  This pattern is called the DAO (Data Access Object) pattern.
 * ============================================================
 */
public interface BookDAO {

    /**
     * Insert a new book record into the database.
     * @param book  The Book object to save.
     * @return true if the insert succeeded, false otherwise.
     */
    boolean addBook(Book book);

    /**
     * Retrieve ALL books from the database.
     * @return ArrayList of all Book objects.
     */
    ArrayList<Book> getAllBooks();

    /**
     * Retrieve a single book by its primary key.
     * @param bookId  The ID to look up.
     * @return Book object if found, null if not.
     */
    Book getBookById(int bookId);

    /**
     * Update an existing book's details in the database.
     * @param book  Book object with updated field values.
     * @return true if the update succeeded, false otherwise.
     */
    boolean updateBook(Book book);

    /**
     * Delete a book record from the database.
     * @param bookId  The ID of the book to delete.
     * @return true if the delete succeeded, false otherwise.
     */
    boolean deleteBook(int bookId);

    /**
     * Search books whose title contains the given keyword.
     * @param title  Partial or full title to search for.
     * @return ArrayList of matching Book objects.
     */
    ArrayList<Book> searchByTitle(String title);

    /**
     * Search books whose author name contains the given keyword.
     * @param author  Partial or full author name to search for.
     * @return ArrayList of matching Book objects.
     */
    ArrayList<Book> searchByAuthor(String author);
}
