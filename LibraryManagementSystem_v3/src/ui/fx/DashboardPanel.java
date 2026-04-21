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
import service.TransactionService;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================
 *  CLASS: DashboardPanel  (JavaFX UI)
 * ============================================================
 *  Home screen shown first after login. Contains:
 *  → Welcome banner with user name + role
 *  → 4 live stat cards (books, available, borrowed, overdue)
 *  → Quick action buttons (shortcuts to other panels)
 *  → Recent activity table (last 5 transactions)
 *  → "My active loans" section for members
 * ============================================================
 */
public class DashboardPanel {

    private final AuthService       authService;
    private final BookService       bookService;
    private final TransactionService txService;

    // Callback so quick-action buttons can switch panels
    private final Runnable goToBooks;
    private final Runnable goToBorrow;
    private final Runnable goToReports;
    private final Runnable goToMembers;

    private VBox view;

    public DashboardPanel(AuthService authService,
                          Runnable goToBooks, Runnable goToBorrow,
                          Runnable goToReports, Runnable goToMembers) {
        this.authService  = authService;
        this.bookService  = new BookService();
        this.txService    = new TransactionService();
        this.goToBooks    = goToBooks;
        this.goToBorrow   = goToBorrow;
        this.goToReports  = goToReports;
        this.goToMembers  = goToMembers;
        buildView();
    }

    public VBox getView() { return view; }

    public void refresh() {
        view.getChildren().clear();
        buildContent();
    }

    // ══════════════════════════════════════════════════════════
    //  BUILD
    // ══════════════════════════════════════════════════════════
    private void buildView() {
        view = new VBox(16);
        view.setPadding(new Insets(24));
        view.setStyle(Styles.ROOT_BG);
        buildContent();
    }

    private void buildContent() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox inner = new VBox(16);
        inner.setPadding(new Insets(0, 4, 24, 4));

        inner.getChildren().addAll(
                buildWelcomeBanner(),
                buildStatCards(),
                buildQuickActions(),
                buildBottomRow()
        );

        scroll.setContent(inner);
        view.getChildren().add(scroll);
    }

    // ══════════════════════════════════════════════════════════
    //  WELCOME BANNER
    // ══════════════════════════════════════════════════════════
    private HBox buildWelcomeBanner() {
        HBox banner = new HBox();
        banner.setPadding(new Insets(24, 28, 24, 28));
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setStyle(
                "-fx-background-color: " + Styles.NAVY + ";" +
                        "-fx-background-radius: 12;"
        );

        VBox textBox = new VBox(6);
        String name = authService.getCurrentUser().getName();
        String role = authService.getCurrentUser().getRole();

        String greeting = getGreeting();
        Label greetLabel = new Label(greeting + ", " + name + "! 👋");
        greetLabel.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: white;"
        );

        Label roleLabel = new Label(
                role.equals("LIBRARIAN")
                        ? "You have full administrative access to the library system."
                        : "Welcome to your library portal. Browse, borrow, and manage your books."
        );
        roleLabel.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: #A0AEC0;"
        );
        textBox.getChildren().addAll(greetLabel, roleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Right side: date display
        VBox dateBox = new VBox(4);
        dateBox.setAlignment(Pos.CENTER_RIGHT);
        Label dateLabel = new Label(
                java.time.LocalDate.now()
                        .format(DateTimeFormatter.ofPattern("EEEE, MMMM d yyyy"))
        );
        dateLabel.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: #A0AEC0;"
        );
        Label timeIcon = new Label("📅");
        timeIcon.setStyle("-fx-font-size: 28px;");
        dateBox.getChildren().addAll(timeIcon, dateLabel);

        banner.getChildren().addAll(textBox, spacer, dateBox);
        return banner;
    }

    // ══════════════════════════════════════════════════════════
    //  STAT CARDS
    // ══════════════════════════════════════════════════════════
    private HBox buildStatCards() {
        ArrayList<Book> books   = bookService.getAllBooks();
        long total     = books.size();
        long available = books.stream().filter(Book::isAvailable).count();
        long borrowed  = total - available;
        long overdue   = txService.getOverdueBorrows().size();

        HBox row = new HBox(14);

        // For members also show their personal loan count
        int userId = authService.getCurrentUser().getUserId();
        ArrayList<BookTransaction> myHistory = txService.getMyHistory(userId);
        long myLoans = myHistory.stream()
                .filter(t -> t.getTransactionType() == BookTransaction.TransactionType.BORROW)
                .count();

        if (authService.isLibrarian()) {
            row.getChildren().addAll(
                    statCard("📚", "Total Books",    String.valueOf(total),    "#1B2B4B", "#EBF4FF"),
                    statCard("✅", "Available",       String.valueOf(available), "#065F46", "#D1FAE5"),
                    statCard("📤", "Borrowed",        String.valueOf(borrowed),  "#92400E", "#FEF3C7"),
                    statCard("⚠",  "Overdue",         String.valueOf(overdue),   "#991B1B", "#FEE2E2")
            );
        } else {
            row.getChildren().addAll(
                    statCard("📚", "Total Books",     String.valueOf(total),    "#1B2B4B", "#EBF4FF"),
                    statCard("✅", "Available Now",   String.valueOf(available), "#065F46", "#D1FAE5"),
                    statCard("📖", "My Borrows",      String.valueOf(myLoans),   "#92400E", "#FEF3C7"),
                    statCard("⚠",  "My Overdue",      String.valueOf(
                                    txService.getOverdueBorrows().stream()
                                            .filter(t -> t.getUserId() == userId).count()),
                            "#991B1B", "#FEE2E2")
            );
        }

        for (javafx.scene.Node n : row.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        return row;
    }

    private VBox statCard(String icon, String label, String value,
                          String textColor, String bgColor) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(18, 20, 18, 20));
        card.setStyle(
                "-fx-background-color: " + bgColor + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.06), 8, 0, 0, 2);"
        );

        Label iconLbl  = new Label(icon);  iconLbl.setStyle("-fx-font-size: 24px;");
        Label valueLbl = new Label(value);
        valueLbl.setStyle(
                "-fx-font-size: 30px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + textColor + ";"
        );
        Label nameLbl = new Label(label);
        nameLbl.setStyle(
                "-fx-font-size: 12px; -fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + textColor + "; -fx-opacity: 0.75;"
        );
        card.getChildren().addAll(iconLbl, valueLbl, nameLbl);
        return card;
    }

    // ══════════════════════════════════════════════════════════
    //  QUICK ACTIONS
    // ══════════════════════════════════════════════════════════
    private VBox buildQuickActions() {
        VBox card = new VBox(14);
        card.setStyle(Styles.CARD);

        Label heading = new Label("⚡  Quick Actions");
        heading.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        HBox buttons = new HBox(12);
        buttons.setAlignment(Pos.CENTER_LEFT);

        buttons.getChildren().addAll(
                quickBtn("📖  Browse Books",    Styles.BTN_PRIMARY,    goToBooks),
                quickBtn("📥  Borrow a Book",   Styles.BTN_SUCCESS,    goToBorrow),
                quickBtn("📤  Return a Book",   Styles.BTN_SECONDARY,  goToBorrow)
        );

        if (authService.isLibrarian()) {
            buttons.getChildren().addAll(
                    quickBtn("📊  View Reports",  Styles.BTN_SECONDARY, goToReports),
                    quickBtn("👥  Manage Members",Styles.BTN_SECONDARY, goToMembers)
            );
        }

        card.getChildren().addAll(heading, buttons);
        return card;
    }

    private Button quickBtn(String text, String style, Runnable action) {
        Button btn = new Button(text);
        btn.setStyle(style);
        btn.setPrefHeight(38);
        btn.setOnAction(e -> action.run());
        return btn;
    }

    // ══════════════════════════════════════════════════════════
    //  BOTTOM ROW — Recent Activity + My Loans
    // ══════════════════════════════════════════════════════════
    private HBox buildBottomRow() {
        HBox row = new HBox(14);
        row.getChildren().addAll(buildRecentActivity(), buildMyLoans());
        HBox.setHgrow(buildRecentActivity(), Priority.ALWAYS);
        row.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));
        return row;
    }

    // ── Recent Activity (last 5 transactions) ─────────────────
    @SuppressWarnings("unchecked")
    private VBox buildRecentActivity() {
        VBox card = new VBox(12);
        card.setStyle(Styles.CARD);

        Label heading = new Label("🕐  Recent Activity");
        heading.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        ArrayList<BookTransaction> all = txService.getAllHistory();
        List<BookTransaction> recent = all.stream().limit(5).toList();

        if (recent.isEmpty()) {
            Label none = new Label("No activity yet.");
            none.setStyle(Styles.SUBTITLE);
            card.getChildren().addAll(heading, none);
            return card;
        }

        TableView<BookTransaction> tv = new TableView<>();
        tv.setStyle(Styles.TABLE_STYLE);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPrefHeight(200);

        TableColumn<BookTransaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                BookTransaction tx = getTableView().getItems().get(getIndex());
                boolean isBorrow = tx.getTransactionType() == BookTransaction.TransactionType.BORROW;
                Label badge = new Label(isBorrow ? "BORROW" : "RETURN");
                badge.setStyle(isBorrow ? Styles.BADGE_BORROWED : Styles.BADGE_AVAILABLE);
                setGraphic(badge); setText(null);
            }
        });
        typeCol.setMaxWidth(80);

        TableColumn<BookTransaction, String> bookCol = new TableColumn<>("Book");
        bookCol.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getBookTitle() != null
                                ? d.getValue().getBookTitle() : "Book#" + d.getValue().getBookId()
                )
        );

        TableColumn<BookTransaction, String> userCol = new TableColumn<>("User");
        userCol.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getUserName() != null
                                ? d.getValue().getUserName() : "User#" + d.getValue().getUserId()
                )
        );
        if (!authService.isLibrarian()) userCol.setVisible(false);

        TableColumn<BookTransaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d ->
                new javafx.beans.property.SimpleStringProperty(
                        d.getValue().getTransactionDate() != null
                                ? d.getValue().getTransactionDate()
                                .format(DateTimeFormatter.ofPattern("dd MMM yyyy")) : ""
                )
        );

        tv.getColumns().addAll(typeCol, bookCol, userCol, dateCol);
        tv.setItems(FXCollections.observableArrayList(recent));

        card.getChildren().addAll(heading, tv);
        return card;
    }

    // ── My Active Loans ───────────────────────────────────────
    private VBox buildMyLoans() {
        VBox card = new VBox(12);
        card.setStyle(Styles.CARD);

        Label heading = new Label("📕  My Active Loans");
        heading.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        int userId = authService.getCurrentUser().getUserId();
        ArrayList<Book> allBooks = bookService.getAllBooks();
        ArrayList<BookTransaction> myLoans = new ArrayList<>();

        for (Book b : allBooks) {
            if (!b.isAvailable()) {
                BookTransaction active =
                        new dao.TransactionDAOImpl().getActiveBorrow(b.getBookId());
                if (active != null && active.getUserId() == userId) {
                    active.setBookTitle(b.getTitle());
                    myLoans.add(active);
                }
            }
        }

        if (myLoans.isEmpty()) {
            Label none = new Label("You have no active loans.");
            none.setStyle(Styles.SUBTITLE);
            Button borrowBtn = new Button("📥  Borrow a Book");
            borrowBtn.setStyle(Styles.BTN_PRIMARY);
            borrowBtn.setOnAction(e -> goToBorrow.run());
            card.getChildren().addAll(heading, none, borrowBtn);
            return card;
        }

        VBox loanList = new VBox(10);
        for (BookTransaction loan : myLoans) {
            HBox loanRow = new HBox(10);
            loanRow.setAlignment(Pos.CENTER_LEFT);
            loanRow.setPadding(new Insets(10));
            loanRow.setStyle(
                    "-fx-background-color: " + (loan.isOverdue() ? "#FEF2F2" : "#F9FAFB") + ";" +
                            "-fx-background-radius: 8;"
            );

            Label bookIcon = new Label(loan.isOverdue() ? "⚠" : "📗");
            bookIcon.setStyle("-fx-font-size: 18px;");

            VBox info = new VBox(2);
            Label titleLbl = new Label(loan.getBookTitle() != null
                    ? loan.getBookTitle() : "Book#" + loan.getBookId());
            titleLbl.setStyle(
                    "-fx-font-size: 13px; -fx-font-weight: bold;" +
                            "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
            );
            String dueStr = loan.getDueDate() != null ? loan.getDueDate().toString() : "N/A";
            Label dueLbl = new Label(
                    loan.isOverdue()
                            ? "Overdue by " + loan.getDaysOverdue() + " days — Due: " + dueStr
                            : "Due: " + dueStr
            );
            dueLbl.setStyle(
                    "-fx-font-size: 11px; -fx-font-family: 'Segoe UI';" +
                            "-fx-text-fill: " + (loan.isOverdue() ? Styles.DANGER : Styles.TEXT_GREY) + ";"
            );
            info.getChildren().addAll(titleLbl, dueLbl);
            loanRow.getChildren().addAll(bookIcon, info);
            loanList.getChildren().add(loanRow);
        }

        card.getChildren().addAll(heading, loanList);
        return card;
    }

    // ── Greeting based on time of day ─────────────────────────
    private String getGreeting() {
        int hour = java.time.LocalTime.now().getHour();
        if (hour < 12) return "Good morning";
        if (hour < 17) return "Good afternoon";
        return "Good evening";
    }
}