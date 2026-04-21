package ui.fx;

import dao.TransactionDAOImpl;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Book;
import model.BookTransaction;
import service.AuthService;
import service.BookService;
import service.TransactionService;

import java.util.ArrayList;

/**
 * ============================================================
 *  CLASS: BorrowPanel  (JavaFX UI)
 * ============================================================
 *  Borrow and Return screen. Layout:
 *
 *  ┌──────────────────────┬───────────────────────┐
 *  │  Available Books     │  My Active Loans       │
 *  │  (left table)        │  (right table)         │
 *  │                      │                        │
 *  │  [Borrow Selected]   │  [Return Selected]     │
 *  └──────────────────────┴───────────────────────┘
 * ============================================================
 */
public class BorrowPanel {

    private final AuthService       authService;
    private final BookService       bookService;
    private final TransactionService txService;

    private TableView<Book>            availableTable;
    private TableView<BookTransaction> loansTable;
    private VBox                       view;

    public BorrowPanel(AuthService authService) {
        this.authService = authService;
        this.bookService = new BookService();
        this.txService   = new TransactionService();
        buildView();
    }

    public VBox getView() { return view; }

    public void refresh() {
        refreshAvailable();
        refreshLoans();
    }

    // ══════════════════════════════════════════════════════════
    //  BUILD VIEW
    // ══════════════════════════════════════════════════════════
    private void buildView() {
        view = new VBox(16);
        view.setPadding(new Insets(24));
        view.setStyle(Styles.ROOT_BG);

        // Page title
        VBox titleBox = new VBox(2);
        Label title = new Label("Borrow & Return");
        title.setStyle(Styles.TITLE);
        Label sub = new Label(
            "Loan period: " + txService.getLoanDays() + " days  •  " +
            "Max per member: " + txService.getMaxBorrowLimit() + " books  •  " +
            "Fine: ₹" + (int)txService.getFinePerDay() + "/day overdue"
        );
        sub.setStyle(Styles.SUBTITLE);
        titleBox.getChildren().addAll(title, sub);

        // Two-column layout
        HBox columns = new HBox(16);
        VBox.setVgrow(columns, Priority.ALWAYS);
        columns.getChildren().addAll(
            buildAvailableColumn(),
            buildLoansColumn()
        );

        view.getChildren().addAll(titleBox, columns);
    }

    // ══════════════════════════════════════════════════════════
    //  LEFT COLUMN — Available Books
    // ══════════════════════════════════════════════════════════
    private VBox buildAvailableColumn() {
        VBox col = new VBox(12);
        col.setStyle(Styles.CARD);
        HBox.setHgrow(col, Priority.ALWAYS);

        Label heading = new Label("📗  Available Books");
        heading.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        availableTable = buildAvailableTable();
        VBox.setVgrow(availableTable, Priority.ALWAYS);
        refreshAvailable();

        Button borrowBtn = new Button("📥  Borrow Selected Book");
        borrowBtn.setStyle(Styles.BTN_PRIMARY);
        borrowBtn.setMaxWidth(Double.MAX_VALUE);
        borrowBtn.setOnAction(e -> handleBorrow());

        col.getChildren().addAll(heading, availableTable, borrowBtn);
        return col;
    }

    // ══════════════════════════════════════════════════════════
    //  RIGHT COLUMN — My Active Loans
    // ══════════════════════════════════════════════════════════
    private VBox buildLoansColumn() {
        VBox col = new VBox(12);
        col.setStyle(Styles.CARD);
        HBox.setHgrow(col, Priority.ALWAYS);

        Label heading = new Label("📕  My Active Loans");
        heading.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        loansTable = buildLoansTable();
        VBox.setVgrow(loansTable, Priority.ALWAYS);
        refreshLoans();

        Button returnBtn = new Button("📤  Return Selected Book");
        returnBtn.setStyle(Styles.BTN_DANGER);
        returnBtn.setMaxWidth(Double.MAX_VALUE);
        returnBtn.setOnAction(e -> handleReturn());

        col.getChildren().addAll(heading, loansTable, returnBtn);
        return col;
    }

    // ══════════════════════════════════════════════════════════
    //  AVAILABLE BOOKS TABLE
    // ══════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private TableView<Book> buildAvailableTable() {
        TableView<Book> tv = new TableView<>();
        tv.setStyle(Styles.TABLE_STYLE);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(new Label("No books currently available."));

        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("bookId"));
        idCol.setMaxWidth(50);

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("title"));

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("author"));

        tv.getColumns().addAll(idCol, titleCol, authorCol);
        return tv;
    }

    // ══════════════════════════════════════════════════════════
    //  ACTIVE LOANS TABLE
    // ══════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private TableView<BookTransaction> buildLoansTable() {
        TableView<BookTransaction> tv = new TableView<>();
        tv.setStyle(Styles.TABLE_STYLE);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(new Label("No active loans."));

        TableColumn<BookTransaction, Integer> idCol = new TableColumn<>("Book ID");
        idCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("bookId"));
        idCol.setMaxWidth(70);

        TableColumn<BookTransaction, String> titleCol = new TableColumn<>("Book Title");
        titleCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("bookTitle"));

        TableColumn<BookTransaction, String> dueCol = new TableColumn<>("Due Date");
        dueCol.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDueDate() != null
                ? d.getValue().getDueDate().toString()
                : "N/A"
            )
        );

        // Overdue indicator column
        TableColumn<BookTransaction, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                BookTransaction tx = getTableView().getItems().get(getIndex());
                Label badge = tx.isOverdue()
                    ? new Label("⚠ OVERDUE")
                    : new Label("On Loan");
                badge.setStyle(tx.isOverdue() ? Styles.BADGE_BORROWED : Styles.BADGE_AVAILABLE);
                setGraphic(badge);
                setText(null);
            }
        });

        tv.getColumns().addAll(idCol, titleCol, dueCol, statusCol);
        return tv;
    }

    // ══════════════════════════════════════════════════════════
    //  REFRESH HELPERS
    // ══════════════════════════════════════════════════════════
    private void refreshAvailable() {
        ArrayList<Book> all = bookService.getAllBooks();
        ArrayList<Book> available = new ArrayList<>();
        for (Book b : all) if (b.isAvailable()) available.add(b);
        availableTable.setItems(FXCollections.observableArrayList(available));
    }

    private void refreshLoans() {
        int userId = authService.getCurrentUser().getUserId();
        ArrayList<Book> all = bookService.getAllBooks();
        ArrayList<BookTransaction> myLoans = new ArrayList<>();

        for (Book b : all) {
            if (!b.isAvailable()) {
                BookTransaction active = new TransactionDAOImpl().getActiveBorrow(b.getBookId());
                if (active != null && active.getUserId() == userId) {
                    // Set the title for display since it may not come from the JOIN
                    active.setBookTitle(b.getTitle());
                    myLoans.add(active);
                }
            }
        }
        loansTable.setItems(FXCollections.observableArrayList(myLoans));
    }

    // ══════════════════════════════════════════════════════════
    //  BORROW ACTION
    // ══════════════════════════════════════════════════════════
    private void handleBorrow() {
        Book selected = availableTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                      "Please select a book from the Available Books list.");
            return;
        }

        int userId = authService.getCurrentUser().getUserId();
        String error = txService.borrowBook(selected.getBookId(), userId);

        if (error == null) {
            refresh();
            showAlert(Alert.AlertType.INFORMATION, "Borrowed!",
                "✅  \"" + selected.getTitle() + "\" borrowed successfully!\n\n" +
                "Due back in " + txService.getLoanDays() + " days.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Cannot Borrow", error);
        }
    }

    // ══════════════════════════════════════════════════════════
    //  RETURN ACTION
    // ══════════════════════════════════════════════════════════
    private void handleReturn() {
        BookTransaction selected = loansTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                      "Please select a book from My Active Loans list.");
            return;
        }

        int userId = authService.getCurrentUser().getUserId();
        String result = txService.returnBook(selected.getBookId(), userId);
        refresh();

        Alert.AlertType type = result.startsWith("✅") || result.contains("returned")
            ? Alert.AlertType.INFORMATION
            : Alert.AlertType.WARNING;
        showAlert(type, "Return Result", result);
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
