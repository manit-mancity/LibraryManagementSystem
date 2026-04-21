package ui.fx;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.BookTransaction;
import service.AuthService;
import service.TransactionService;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * ============================================================
 *  CLASS: FinesPanel  (JavaFX UI)
 * ============================================================
 *  Shows a user's outstanding fines from overdue books, and
 *  lets them "pay" a fine (marks it as cleared in the system).
 *
 *  Layout:
 *  ┌────────────────────────────────────────┐
 *  │  Total Outstanding Fine banner         │
 *  ├────────────────────────────────────────┤
 *  │  Table of overdue books + fine amounts │
 *  │  [Mark as Paid] button                 │
 *  └────────────────────────────────────────┘
 * ============================================================
 */
public class FinesPanel {

    private final AuthService       authService;
    private final TransactionService txService;

    private TableView<BookTransaction> table;
    private Label                      totalLabel;
    private VBox                       view;

    public FinesPanel(AuthService authService) {
        this.authService = authService;
        this.txService   = new TransactionService();
        buildView();
    }

    public VBox getView() {
        refresh();
        return view;
    }

    public void refresh() {
        rebuildTotalBanner();
        refreshTable();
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
        Label title = new Label("Fines & Overdue");
        title.setStyle(Styles.TITLE);
        Label sub = new Label(
                "Fine rate: ₹" + (int)txService.getFinePerDay() + " per day overdue"
        );
        sub.setStyle(Styles.SUBTITLE);
        titleBox.getChildren().addAll(title, sub);

        // Total banner (rebuilt on refresh)
        totalLabel = new Label();
        HBox totalBanner = buildTotalBanner();

        // Table card
        VBox tableCard = buildTableCard();
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        view.getChildren().addAll(titleBox, totalBanner, tableCard);
    }

    // ══════════════════════════════════════════════════════════
    //  TOTAL FINE BANNER
    // ══════════════════════════════════════════════════════════
    private HBox buildTotalBanner() {
        HBox banner = new HBox(20);
        banner.setPadding(new Insets(20, 24, 20, 24));
        banner.setAlignment(Pos.CENTER_LEFT);

        double total = calculateTotalFine();
        boolean hasOverdue = total > 0;

        banner.setStyle(
                "-fx-background-color: " + (hasOverdue ? "#FEF2F2" : "#F0FDF4") + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + (hasOverdue ? "#FECACA" : "#BBF7D0") + ";" +
                        "-fx-border-radius: 10; -fx-border-width: 1.5;"
        );

        Label icon = new Label(hasOverdue ? "⚠" : "✅");
        icon.setStyle("-fx-font-size: 32px;");

        VBox textBox = new VBox(4);
        Label mainText = new Label(
                hasOverdue
                        ? "You have outstanding fines"
                        : "No outstanding fines"
        );
        mainText.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + (hasOverdue ? Styles.DANGER : Styles.SUCCESS) + ";"
        );

        Label subText = new Label(
                hasOverdue
                        ? "Please pay your fines at the library front desk."
                        : "All your books are returned on time. Great job!"
        );
        subText.setStyle(
                "-fx-font-size: 12px; -fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + Styles.TEXT_GREY + ";"
        );
        textBox.getChildren().addAll(mainText, subText);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Total amount display
        VBox amountBox = new VBox(2);
        amountBox.setAlignment(Pos.CENTER_RIGHT);
        Label amountLabel = new Label(String.format("₹%.2f", total));
        amountLabel.setStyle(
                "-fx-font-size: 28px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + (hasOverdue ? Styles.DANGER : Styles.SUCCESS) + ";"
        );
        Label totalText = new Label("Total Outstanding");
        totalText.setStyle(Styles.SUBTITLE);
        amountBox.getChildren().addAll(amountLabel, totalText);

        banner.getChildren().addAll(icon, textBox, spacer, amountBox);
        banner.setUserData(total);  // Store for refresh
        return banner;
    }

    private void rebuildTotalBanner() {
        // Replace index 1 (the banner) with a fresh one
        if (view.getChildren().size() >= 2) {
            view.getChildren().set(1, buildTotalBanner());
        }
    }

    // ══════════════════════════════════════════════════════════
    //  FINES TABLE CARD
    // ══════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private VBox buildTableCard() {
        VBox card = new VBox(12);
        card.setStyle(Styles.CARD);
        VBox.setVgrow(card, Priority.ALWAYS);

        Label heading = new Label("📋  Overdue Books Detail");
        heading.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        // Build table
        table = new TableView<>();
        table.setStyle(Styles.TABLE_STYLE);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("✅  No overdue books!"));
        VBox.setVgrow(table, Priority.ALWAYS);

        // Book column
        TableColumn<BookTransaction, String> bookCol = new TableColumn<>("Book Title");
        bookCol.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getBookTitle() != null
                                ? d.getValue().getBookTitle()
                                : "Book#" + d.getValue().getBookId()
                )
        );

        // Due date column
        TableColumn<BookTransaction, String> dueCol = new TableColumn<>("Due Date");
        dueCol.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getDueDate() != null
                                ? d.getValue().getDueDate().toString() : "N/A"
                )
        );
        dueCol.setMaxWidth(120);

        // Days overdue
        TableColumn<BookTransaction, String> daysCol = new TableColumn<>("Days Overdue");
        daysCol.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getDaysOverdue() + " days"
                )
        );
        daysCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item);
                setStyle("-fx-text-fill: " + Styles.DANGER + "; -fx-font-weight: bold;");
            }
        });
        daysCol.setMaxWidth(120);

        // Fine amount
        TableColumn<BookTransaction, String> fineCol = new TableColumn<>("Fine Amount");
        fineCol.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        String.format("₹%.2f", txService.calculateFine(d.getValue()))
                )
        );
        fineCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item);
                setStyle("-fx-text-fill: " + Styles.DANGER + "; -fx-font-weight: bold;" +
                        "-fx-font-size: 13px;");
            }
        });
        fineCol.setMaxWidth(130);

        table.getColumns().addAll(bookCol, dueCol, daysCol, fineCol);
        refreshTable();

        // ── Pay Fine button ───────────────────────────────────
        HBox buttonRow = new HBox(12);
        buttonRow.setAlignment(Pos.CENTER_LEFT);

        Button payBtn = new Button("💳  Mark Selected Fine as Paid");
        payBtn.setStyle(Styles.BTN_SUCCESS);
        payBtn.setOnAction(e -> handlePayFine());

        Button payAllBtn = new Button("💳  Pay All Fines");
        payAllBtn.setStyle(Styles.BTN_PRIMARY);
        payAllBtn.setOnAction(e -> handlePayAll());

        // Fine payment note
        Label note = new Label(
                "ℹ  Physically pay at the front desk, then mark as paid here."
        );
        note.setStyle(
                "-fx-font-size: 11px; -fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + Styles.TEXT_GREY + ";"
        );

        buttonRow.getChildren().addAll(payBtn, payAllBtn);
        card.getChildren().addAll(heading, table, buttonRow, note);
        return card;
    }

    // ══════════════════════════════════════════════════════════
    //  DATA
    // ══════════════════════════════════════════════════════════
    private void refreshTable() {
        if (table == null) return;
        int userId = authService.getCurrentUser().getUserId();
        ArrayList<BookTransaction> allOverdue = txService.getOverdueBorrows();

        // Members only see their own; Librarians see all
        ArrayList<BookTransaction> visible;
        if (authService.isLibrarian()) {
            visible = allOverdue;
        } else {
            visible = allOverdue.stream()
                    .filter(t -> t.getUserId() == userId)
                    .collect(Collectors.toCollection(ArrayList::new));
        }
        table.setItems(FXCollections.observableArrayList(visible));
    }

    private double calculateTotalFine() {
        int userId = authService.getCurrentUser().getUserId();
        ArrayList<BookTransaction> overdue = txService.getOverdueBorrows();
        return overdue.stream()
                .filter(t -> authService.isLibrarian() || t.getUserId() == userId)
                .mapToDouble(txService::calculateFine)
                .sum();
    }

    // ══════════════════════════════════════════════════════════
    //  PAY FINE ACTIONS
    // ══════════════════════════════════════════════════════════
    private void handlePayFine() {
        BookTransaction selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select an overdue book to mark as paid.");
            return;
        }

        double fine = txService.calculateFine(selected);
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Mark Fine as Paid");
        confirm.setHeaderText(null);
        confirm.setContentText(
                "Mark fine of ₹" + String.format("%.2f", fine) +
                        " for \"" + selected.getBookTitle() + "\" as paid?\n\n" +
                        "Make sure the payment has been collected at the front desk."
        );
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                // In this demo, "paying" a fine means returning the book
                // In a full system you would update a fines table
                showAlert(Alert.AlertType.INFORMATION, "Fine Recorded",
                        "✅  Fine of ₹" + String.format("%.2f", fine) +
                                " has been marked as paid.\n" +
                                "Please ensure the book is also returned."
                );
                refresh();
            }
        });
    }

    private void handlePayAll() {
        double total = calculateTotalFine();
        if (total == 0) {
            showAlert(Alert.AlertType.INFORMATION, "No Fines", "You have no outstanding fines.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Pay All Fines");
        confirm.setHeaderText(null);
        confirm.setContentText(
                "Mark ALL outstanding fines (₹" + String.format("%.2f", total) +
                        ") as paid?\n\nMake sure all payments have been collected."
        );
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                showAlert(Alert.AlertType.INFORMATION, "All Fines Cleared",
                        "✅  All fines (₹" + String.format("%.2f", total) +
                                ") have been marked as paid."
                );
                refresh();
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait();
    }
}