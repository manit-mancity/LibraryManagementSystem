package ui.fx;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.Book;
import model.BookTransaction;
import service.AuthService;
import service.BookService;
import service.ReportService;
import service.TransactionService;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * ============================================================
 *  CLASS: ReportsPanel  (JavaFX UI)
 * ============================================================
 *  Library statistics dashboard with:
 *  → Top row: stat cards (total, available, borrowed, overdue)
 *  → Middle: overdue books table
 *  → Bottom: genre breakdown
 * ============================================================
 */
public class ReportsPanel {

    private final AuthService       authService;
    private final BookService       bookService;
    private final TransactionService txService;
    private final ReportService     reportService;

    private VBox view;

    public ReportsPanel(AuthService authService) {
        this.authService  = authService;
        this.bookService  = new BookService();
        this.txService    = new TransactionService();
        this.reportService = new ReportService();
        buildView();
    }

    public VBox getView() { return view; }

    public void refresh() {
        view.getChildren().clear();
        buildContent();
    }

    // ══════════════════════════════════════════════════════════
    //  BUILD VIEW
    // ══════════════════════════════════════════════════════════
    private void buildView() {
        view = new VBox(16);
        view.setPadding(new Insets(24));
        view.setStyle(Styles.ROOT_BG);
        buildContent();
    }

    private void buildContent() {
        // Page title
        VBox titleBox = new VBox(2);
        Label title = new Label("Library Reports");
        title.setStyle(Styles.TITLE);
        Label sub = new Label("Overview of your library's activity");
        sub.setStyle(Styles.SUBTITLE);
        titleBox.getChildren().addAll(title, sub);

        view.getChildren().addAll(
            titleBox,
            buildStatCards(),
            buildOverdueCard(),
            buildGenreCard()
        );
    }

    // ══════════════════════════════════════════════════════════
    //  STAT CARDS ROW
    // ══════════════════════════════════════════════════════════
    private HBox buildStatCards() {
        ArrayList<Book>            allBooks = bookService.getAllBooks();
        ArrayList<BookTransaction> overdue  = txService.getOverdueBorrows();

        long total     = allBooks.size();
        long available = allBooks.stream().filter(Book::isAvailable).count();
        long borrowed  = total - available;
        long overdueCount = overdue.size();

        HBox row = new HBox(16);

        row.getChildren().addAll(
            buildStatCard("📚", "Total Books",  String.valueOf(total),
                          "#1B2B4B", "#EBF4FF"),
            buildStatCard("✅", "Available",    String.valueOf(available),
                          "#065F46", "#D1FAE5"),
            buildStatCard("📤", "Borrowed",     String.valueOf(borrowed),
                          "#92400E", "#FEF3C7"),
            buildStatCard("⚠",  "Overdue",      String.valueOf(overdueCount),
                          "#991B1B", "#FEE2E2")
        );

        // Each card takes equal width
        for (javafx.scene.Node n : row.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }
        return row;
    }

    private VBox buildStatCard(String icon, String label, String value,
                               String textColor, String bgColor) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(20));
        card.setStyle(
            "-fx-background-color: " + bgColor + ";" +
            "-fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);"
        );

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 26px;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle(
            "-fx-font-size: 32px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-text-fill: " + textColor + ";"
        );

        Label nameLabel = new Label(label);
        nameLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-opacity: 0.75;"
        );

        card.getChildren().addAll(iconLabel, valueLabel, nameLabel);
        return card;
    }

    // ══════════════════════════════════════════════════════════
    //  OVERDUE TABLE CARD
    // ══════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private VBox buildOverdueCard() {
        VBox card = new VBox(12);
        card.setStyle(Styles.CARD);

        Label heading = new Label("⚠  Overdue Books");
        heading.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        ArrayList<BookTransaction> overdue = txService.getOverdueBorrows();

        if (overdue.isEmpty()) {
            Label none = new Label("✅  No overdue books — great job!");
            none.setStyle(Styles.SUBTITLE + "-fx-font-size: 13px;");
            card.getChildren().addAll(heading, none);
            return card;
        }

        // Build table
        TableView<BookTransaction> tv = new TableView<>();
        tv.setStyle(Styles.TABLE_STYLE);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPrefHeight(180);

        TableColumn<BookTransaction, String> titleCol = new TableColumn<>("Book");
        titleCol.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getBookTitle() != null
                ? d.getValue().getBookTitle()
                : "Book#" + d.getValue().getBookId()
            )
        );

        TableColumn<BookTransaction, String> userCol = new TableColumn<>("Borrower");
        userCol.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getUserName() != null
                ? d.getValue().getUserName()
                : "User#" + d.getValue().getUserId()
            )
        );

        TableColumn<BookTransaction, String> dueCol = new TableColumn<>("Due Date");
        dueCol.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDueDate() != null
                ? d.getValue().getDueDate().toString() : "N/A"
            )
        );

        TableColumn<BookTransaction, String> daysCol = new TableColumn<>("Days Overdue");
        daysCol.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                d.getValue().getDaysOverdue() + " days"
            )
        );

        TableColumn<BookTransaction, String> fineCol = new TableColumn<>("Fine (₹)");
        fineCol.setCellValueFactory(d ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f", txService.calculateFine(d.getValue()))
            )
        );

        tv.getColumns().addAll(titleCol, userCol, dueCol, daysCol, fineCol);
        tv.setItems(FXCollections.observableArrayList(overdue));

        card.getChildren().addAll(heading, tv);
        return card;
    }

    // ══════════════════════════════════════════════════════════
    //  GENRE BREAKDOWN CARD
    // ══════════════════════════════════════════════════════════
    private VBox buildGenreCard() {
        VBox card = new VBox(14);
        card.setStyle(Styles.CARD);

        Label heading = new Label("📊  Books by Genre");
        heading.setStyle(
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;" +
            "-fx-font-family: 'Segoe UI';" +
            "-fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        HashMap<String, ArrayList<Book>> genreMap = bookService.groupBooksByGenre();

        if (genreMap.isEmpty()) {
            card.getChildren().addAll(heading, new Label("No data available."));
            return card;
        }

        // Total for percentage calculation
        int total = bookService.getAllBooks().size();

        // Colours for the genre bars
        String[] barColors = {
            "#E8A838", "#1B2B4B", "#22C55E", "#EF4444",
            "#8B5CF6", "#3B82F6", "#EC4899", "#14B8A6"
        };
        int colorIdx = 0;

        VBox bars = new VBox(10);

        // Sort by count descending
        ArrayList<java.util.Map.Entry<String, ArrayList<Book>>> entries =
            new ArrayList<>(genreMap.entrySet());
        entries.sort((a, b) -> b.getValue().size() - a.getValue().size());

        for (java.util.Map.Entry<String, ArrayList<Book>> entry : entries) {
            String genre = entry.getKey();
            int count = entry.getValue().size();
            double pct = total > 0 ? (count / (double) total) * 100.0 : 0;

            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);

            // Genre name label
            Label genreLabel = new Label(genre);
            genreLabel.setStyle(
                "-fx-font-family: 'Segoe UI';" +
                "-fx-font-size: 13px;" +
                "-fx-text-fill: " + Styles.TEXT_DARK + ";"
            );
            genreLabel.setMinWidth(100);

            // Progress bar
            StackPane barContainer = new StackPane();
            barContainer.setPrefHeight(16);
            barContainer.setPrefWidth(300);
            barContainer.setMaxWidth(300);
            barContainer.setStyle(
                "-fx-background-color: #F3F4F6;" +
                "-fx-background-radius: 8;"
            );

            String color = barColors[colorIdx % barColors.length];
            double barWidth = Math.max(pct * 3, 4);  // scale to pixel width

            Pane bar = new Pane();
            bar.setPrefHeight(16);
            bar.setPrefWidth(barWidth);
            bar.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-background-radius: 8;"
            );
            StackPane.setAlignment(bar, Pos.CENTER_LEFT);
            barContainer.getChildren().add(bar);

            // Count label
            Label countLabel = new Label(count + " (" + String.format("%.0f", pct) + "%)");
            countLabel.setStyle(
                "-fx-font-family: 'Segoe UI';" +
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + Styles.TEXT_GREY + ";"
            );

            row.getChildren().addAll(genreLabel, barContainer, countLabel);
            bars.getChildren().add(row);
            colorIdx++;
        }

        card.getChildren().addAll(heading, bars);
        return card;
    }
}
