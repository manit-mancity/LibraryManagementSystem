package ui.fx;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.Book;
import service.AuthService;
import service.BookService;

import java.util.ArrayList;
import java.util.Optional;

/**
 * ============================================================
 *  CLASS: BooksPanel  (JavaFX UI)
 * ============================================================
 *  The main book management screen with:
 *  → Search bar (filters table in real time)
 *  → TableView showing all books
 *  → Add / Edit / Delete buttons
 *  → Modal dialogs for Add and Edit forms
 * ============================================================
 */
public class BooksPanel {

    private final BookService    bookService;
    private final AuthService    authService;

    // The JavaFX table and its data list
    private TableView<Book>         table;
    private ObservableList<Book>    tableData;

    // Root view returned to MainDashboard
    private VBox view;

    public BooksPanel(AuthService authService) {
        this.authService = authService;
        this.bookService = new BookService();
        buildView();
    }

    // ── Returns the built panel to embed in the dashboard ────
    public VBox getView() {
        refreshTable();   // Always reload fresh data when panel is shown
        return view;
    }

    // ══════════════════════════════════════════════════════════
    //  BUILD THE PANEL
    // ══════════════════════════════════════════════════════════
    private void buildView() {
        view = new VBox(16);
        view.setPadding(new Insets(24));
        view.setStyle(Styles.ROOT_BG);

        view.getChildren().addAll(
            buildHeaderRow(),
            buildTableCard()
        );
    }

    // ── Top row: title + search + action buttons ──────────────
    private HBox buildHeaderRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        // Page title + count
        VBox titleBox = new VBox(2);
        Label title = new Label("Book Management");
        title.setStyle(Styles.TITLE);
        Label sub = new Label("Manage your library collection");
        sub.setStyle(Styles.SUBTITLE);
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Search field
        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search title or author...");
        searchField.setStyle(Styles.SEARCH_FIELD);
        searchField.setPrefWidth(260);

        // Filter table as user types
        searchField.textProperty().addListener((obs, old, newVal) -> {
            filterTable(newVal.trim());
        });

        // Buttons (only shown to librarians)
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Button addBtn = new Button("＋  Add Book");
        addBtn.setStyle(Styles.BTN_PRIMARY);

        Button editBtn = new Button("✏  Edit");
        editBtn.setStyle(Styles.BTN_SECONDARY);

        Button deleteBtn = new Button("🗑  Delete");
        deleteBtn.setStyle(Styles.BTN_DANGER);

        addBtn.setOnAction(e -> showAddDialog());
        editBtn.setOnAction(e -> showEditDialog());
        deleteBtn.setOnAction(e -> handleDelete());

        // Hide write-access buttons from members
        if (authService.isLibrarian()) {
            buttons.getChildren().addAll(addBtn, editBtn, deleteBtn);
        }

        row.getChildren().addAll(titleBox, spacer, searchField, buttons);
        return row;
    }

    // ── Table card ────────────────────────────────────────────
    private VBox buildTableCard() {
        VBox card = new VBox(0);
        card.setStyle(Styles.CARD);
        VBox.setVgrow(card, Priority.ALWAYS);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        // Bottom status bar showing row count
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(10, 4, 4, 4));
        Label countLabel = new Label();
        countLabel.setStyle(Styles.SUBTITLE);

        tableData = FXCollections.observableArrayList();
        table.setItems(tableData);
        refreshTable();

        // Update count label whenever data changes
        tableData.addListener((javafx.collections.ListChangeListener<Book>) c -> {
            countLabel.setText(tableData.size() + " book(s) shown");
        });

        statusBar.getChildren().add(countLabel);
        card.getChildren().addAll(table, statusBar);
        return card;
    }

    // ══════════════════════════════════════════════════════════
    //  BUILD TABLE COLUMNS
    // ══════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private TableView<Book> buildTable() {
        TableView<Book> tv = new TableView<>();
        tv.setStyle(Styles.TABLE_STYLE);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(new Label("No books found."));

        // ID column
        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        idCol.setPrefWidth(50);
        idCol.setMaxWidth(60);

        // Title column
        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(250);

        // Author column
        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setPrefWidth(180);

        // Genre column
        TableColumn<Book, String> genreCol = new TableColumn<>("Genre");
        genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
        genreCol.setPrefWidth(110);

        // Year column
        TableColumn<Book, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("yearPublished"));
        yearCol.setPrefWidth(70);

        // Status column — coloured badge
        TableColumn<Book, Boolean> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("available"));
        statusCol.setPrefWidth(110);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Boolean available, boolean empty) {
                super.updateItem(available, empty);
                if (empty || available == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(available ? "Available" : "Borrowed");
                    badge.setStyle(available ? Styles.BADGE_AVAILABLE : Styles.BADGE_BORROWED);
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        tv.getColumns().addAll(idCol, titleCol, authorCol, genreCol, yearCol, statusCol);
        return tv;
    }

    // ══════════════════════════════════════════════════════════
    //  DATA OPERATIONS
    // ══════════════════════════════════════════════════════════

    private void refreshTable() {
        ArrayList<Book> books = bookService.getAllBooks();
        tableData = FXCollections.observableArrayList(books);
        if (table != null) table.setItems(tableData);
    }

    private void filterTable(String keyword) {
        if (keyword.isEmpty()) {
            refreshTable();
            return;
        }
        ArrayList<Book> all = bookService.getAllBooks();
        ObservableList<Book> filtered = FXCollections.observableArrayList();
        String lower = keyword.toLowerCase();
        for (Book b : all) {
            if (b.getTitle().toLowerCase().contains(lower) ||
                b.getAuthor().toLowerCase().contains(lower) ||
                b.getGenre().toLowerCase().contains(lower)) {
                filtered.add(b);
            }
        }
        table.setItems(filtered);
    }

    // ══════════════════════════════════════════════════════════
    //  ADD BOOK DIALOG
    // ══════════════════════════════════════════════════════════
    private void showAddDialog() {
        Dialog<Book> dialog = new Dialog<>();
        dialog.setTitle("Add New Book");
        dialog.setHeaderText(null);

        // Set dialog size
        dialog.getDialogPane().setPrefWidth(420);

        // Buttons
        ButtonType saveBtn = new ButtonType("Add Book", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        // Form fields
        TextField titleF  = styledField("e.g. The Great Gatsby");
        TextField authorF = styledField("e.g. F. Scott Fitzgerald");
        TextField genreF  = styledField("e.g. Fiction");
        TextField yearF   = styledField("e.g. 1925");
        CheckBox availCB  = new CheckBox("Available for borrowing");
        availCB.setSelected(true);
        availCB.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px;");

        GridPane grid = buildFormGrid(
            new String[]{"Title *", "Author *", "Genre", "Year *"},
            new TextField[]{titleF, authorF, genreF, yearF}
        );
        grid.add(availCB, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().setStyle("-fx-font-family: 'Segoe UI';");

        // Style the OK button
        styleDialogButton(dialog, saveBtn);

        // Convert result
        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    String error = bookService.addBook(
                        titleF.getText(), authorF.getText(),
                        genreF.getText(), Integer.parseInt(yearF.getText()),
                        availCB.isSelected()
                    );
                    if (error != null) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", error);
                        return null;
                    }
                    return new Book(titleF.getText(), authorF.getText(),
                                   genreF.getText(), Integer.parseInt(yearF.getText()),
                                   availCB.isSelected());
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Year must be a number.");
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(b -> {
            if (b != null) {
                refreshTable();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Book added successfully!");
            }
        });
    }

    // ══════════════════════════════════════════════════════════
    //  EDIT BOOK DIALOG
    // ══════════════════════════════════════════════════════════
    private void showEditDialog() {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a book to edit.");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Edit Book");
        dialog.setHeaderText(null);
        dialog.getDialogPane().setPrefWidth(420);

        ButtonType saveBtn = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        // Pre-fill fields with current values
        TextField titleF  = styledField(selected.getTitle());
        TextField authorF = styledField(selected.getAuthor());
        TextField genreF  = styledField(selected.getGenre());
        TextField yearF   = styledField(String.valueOf(selected.getYearPublished()));
        titleF.setText(selected.getTitle());
        authorF.setText(selected.getAuthor());
        genreF.setText(selected.getGenre());
        yearF.setText(String.valueOf(selected.getYearPublished()));

        CheckBox availCB = new CheckBox("Available for borrowing");
        availCB.setSelected(selected.isAvailable());
        availCB.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px;");

        GridPane grid = buildFormGrid(
            new String[]{"Title *", "Author *", "Genre", "Year *"},
            new TextField[]{titleF, authorF, genreF, yearF}
        );
        grid.add(availCB, 1, 4);
        dialog.getDialogPane().setContent(grid);

        styleDialogButton(dialog, saveBtn);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                try {
                    String error = bookService.updateBook(
                        selected.getBookId(),
                        titleF.getText(), authorF.getText(),
                        genreF.getText(), Integer.parseInt(yearF.getText()),
                        availCB.isSelected()
                    );
                    if (error != null) {
                        showAlert(Alert.AlertType.ERROR, "Validation Error", error);
                    } else {
                        refreshTable();
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Book updated successfully!");
                    }
                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Invalid Input", "Year must be a number.");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    // ══════════════════════════════════════════════════════════
    //  DELETE BOOK
    // ══════════════════════════════════════════════════════════
    private void handleDelete() {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a book to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete \"" + selected.getTitle() + "\"?");
        confirm.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            String error = bookService.deleteBook(selected.getBookId());
            if (error == null) {
                refreshTable();
                showAlert(Alert.AlertType.INFORMATION, "Deleted", "Book deleted successfully.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", error);
            }
        }
    }

    // ══════════════════════════════════════════════════════════
    //  FORM HELPERS
    // ══════════════════════════════════════════════════════════

    private TextField styledField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(Styles.TEXT_FIELD);
        field.setPrefWidth(250);
        return field;
    }

    private GridPane buildFormGrid(String[] labels, TextField[] fields) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(14);
        grid.setPadding(new Insets(20, 10, 10, 10));

        for (int i = 0; i < labels.length; i++) {
            Label lbl = new Label(labels[i]);
            lbl.setStyle(Styles.LABEL);
            grid.add(lbl, 0, i);
            grid.add(fields[i], 1, i);
        }
        return grid;
    }

    private void styleDialogButton(Dialog<?> dialog, ButtonType btnType) {
        dialog.getDialogPane().lookupButton(btnType)
              .setStyle(Styles.BTN_PRIMARY);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
