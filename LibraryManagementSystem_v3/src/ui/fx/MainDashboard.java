package ui.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import service.AuthService;

/**
 * ============================================================
 *  CLASS: MainDashboard  (JavaFX UI)  — v2
 * ============================================================
 *  Main window with sidebar navigation. Now includes:
 *  → 🏠 Dashboard (home screen with stats + quick actions)
 *  → 📖 Books     (CRUD book management)
 *  → 🔄 Borrow    (borrow and return books)
 *  → 💰 Fines     (view and pay overdue fines)
 *  → 📊 Reports   (library statistics — librarian only)
 *  → 👥 Members   (user management — librarian only)
 *  → 👤 Profile   (edit your own account)
 *  → 🚪 Logout
 * ============================================================
 */
public class MainDashboard {

    private final Stage       stage;
    private final AuthService authService;

    private StackPane contentArea;

    // All panels — created once, reused
    private DashboardPanel dashboardPanel;
    private BooksPanel     booksPanel;
    private BorrowPanel    borrowPanel;
    private FinesPanel     finesPanel;
    private ReportsPanel   reportsPanel;
    private MembersPanel   membersPanel;
    private ProfilePanel   profilePanel;

    // Nav buttons
    private Button btnDashboard;
    private Button btnBooks;
    private Button btnBorrow;
    private Button btnFines;
    private Button btnReports;
    private Button btnMembers;
    private Button btnProfile;

    public MainDashboard(Stage stage, AuthService authService) {
        this.stage       = stage;
        this.authService = authService;
    }

    public void show() {
        // Initialise all panels
        booksPanel     = new BooksPanel(authService);
        borrowPanel    = new BorrowPanel(authService);
        finesPanel     = new FinesPanel(authService);
        reportsPanel   = new ReportsPanel(authService);
        membersPanel   = new MembersPanel(authService);
        profilePanel   = new ProfilePanel(authService);

        // Dashboard needs callbacks so its quick-action buttons can navigate
        dashboardPanel = new DashboardPanel(
                authService,
                () -> navigateTo("books"),
                () -> navigateTo("borrow"),
                () -> navigateTo("reports"),
                () -> navigateTo("members")
        );

        BorderPane root = new BorderPane();
        root.setStyle(Styles.ROOT_BG);
        root.setLeft(buildSidebar());

        // Right side: top bar + content
        HBox topBar    = buildTopBar();
        contentArea    = new StackPane();
        contentArea.setStyle(Styles.ROOT_BG);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        VBox rightSide = new VBox(0);
        rightSide.getChildren().addAll(topBar, contentArea);
        VBox.setVgrow(contentArea, Priority.ALWAYS);
        root.setCenter(rightSide);

        // Default: show dashboard
        navigateTo("dashboard");

        Scene scene = new Scene(root, MainApp.WIDTH, MainApp.HEIGHT);
        stage.setScene(scene);
    }

    // ══════════════════════════════════════════════════════════
    //  SIDEBAR
    // ══════════════════════════════════════════════════════════
    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(220);
        sidebar.setMinWidth(220);
        sidebar.setStyle(Styles.SIDEBAR);

        // Logo area
        VBox logoArea = new VBox(4);
        logoArea.setAlignment(Pos.CENTER_LEFT);
        logoArea.setPadding(new Insets(28, 20, 28, 24));
        logoArea.setStyle("-fx-background-color: #141F33;");

        Label logoIcon = new Label("📚");
        logoIcon.setStyle("-fx-font-size: 28px;");
        Label logoText = new Label("LibraryMS");
        logoText.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: white;"
        );
        logoArea.getChildren().addAll(logoIcon, logoText);

        // Nav section label
        Label navLabel = navSectionLabel("MENU");

        // Nav buttons
        btnDashboard = buildNavButton("🏠   Dashboard",        "dashboard");
        btnBooks     = buildNavButton("📖   Books",            "books");
        btnBorrow    = buildNavButton("🔄   Borrow / Return",  "borrow");
        btnFines     = buildNavButton("💰   Fines",            "fines");

        Label adminLabel = navSectionLabel("ADMIN");
        btnReports   = buildNavButton("📊   Reports",          "reports");
        btnMembers   = buildNavButton("👥   Members",          "members");

        Label accountLabel = navSectionLabel("ACCOUNT");
        btnProfile   = buildNavButton("👤   My Profile",       "profile");

        // Lock admin-only buttons from members
        if (!authService.isLibrarian()) {
            lockButton(btnReports);
            lockButton(btnMembers);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Logout button
        Button btnLogout = new Button("🚪   Logout");
        btnLogout.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #EF4444;" +
                        "-fx-font-size: 14px; -fx-font-family: 'Segoe UI';" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 20 14 24;" +
                        "-fx-cursor: hand; -fx-pref-width: 220;"
        );
        btnLogout.setOnAction(e -> handleLogout());

        Label version = new Label("v2.0  •  Java + MySQL");
        version.setStyle(
                "-fx-font-size: 10px; -fx-text-fill: #2D3748; -fx-padding: 0 0 16 24;"
        );

        sidebar.getChildren().addAll(
                logoArea, navLabel,
                btnDashboard, btnBooks, btnBorrow, btnFines,
                adminLabel, btnReports, btnMembers,
                accountLabel, btnProfile,
                spacer, btnLogout, version
        );
        return sidebar;
    }

    private Label navSectionLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle(
                "-fx-font-size: 10px; -fx-font-weight: bold;" +
                        "-fx-text-fill: #4A5568; -fx-font-family: 'Segoe UI';" +
                        "-fx-padding: 16 0 6 24;"
        );
        return lbl;
    }

    private Button buildNavButton(String text, String target) {
        Button btn = new Button(text);
        btn.setStyle(Styles.NAV_BTN);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnMouseEntered(e -> {
            if (!Styles.NAV_BTN_ACTIVE.equals(btn.getStyle())) {
                btn.setStyle(Styles.NAV_BTN.replace("#A0AEC0", "white"));
            }
        });
        btn.setOnMouseExited(e -> {
            if (!Styles.NAV_BTN_ACTIVE.equals(btn.getStyle())) {
                btn.setStyle(Styles.NAV_BTN);
            }
        });
        btn.setOnAction(e -> navigateTo(target));
        return btn;
    }

    private void lockButton(Button btn) {
        btn.setDisable(true);
        btn.setOpacity(0.4);
    }

    // ══════════════════════════════════════════════════════════
    //  TOP BAR
    // ══════════════════════════════════════════════════════════
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle(Styles.TOP_BAR);
        bar.setPrefHeight(58);

        Label pageTitle = new Label("Dashboard");
        pageTitle.setStyle(
                "-fx-font-size: 17px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
        );
        bar.setUserData(pageTitle);   // stored so navigateTo can update it

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String role = authService.getCurrentUser().getRole();
        String name = authService.getCurrentUser().getName();

        Label roleTag = new Label(role);
        roleTag.setStyle(
                (role.equals("LIBRARIAN")
                        ? "-fx-background-color:#FEF3C7;-fx-text-fill:#92400E;"
                        : "-fx-background-color:#EFF6FF;-fx-text-fill:#1D4ED8;") +
                        "-fx-font-size:11px;-fx-font-weight:bold;" +
                        "-fx-padding:3 10 3 10;-fx-background-radius:12;"
        );
        Label userLabel = new Label("👤  " + name);
        userLabel.setStyle(
                "-fx-font-size: 13px; -fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        HBox userInfo = new HBox(10);
        userInfo.setAlignment(Pos.CENTER_RIGHT);
        userInfo.getChildren().addAll(roleTag, userLabel);
        bar.getChildren().addAll(pageTitle, spacer, userInfo);
        return bar;
    }

    // ══════════════════════════════════════════════════════════
    //  NAVIGATION
    // ══════════════════════════════════════════════════════════
    private void navigateTo(String target) {
        // Reset all button styles
        for (Button b : new Button[]{
                btnDashboard, btnBooks, btnBorrow, btnFines,
                btnReports, btnMembers, btnProfile
        }) { if (b != null) b.setStyle(Styles.NAV_BTN); }

        switch (target) {
            case "dashboard" -> {
                dashboardPanel.refresh();
                contentArea.getChildren().setAll(dashboardPanel.getView());
                btnDashboard.setStyle(Styles.NAV_BTN_ACTIVE);
            }
            case "books" -> {
                contentArea.getChildren().setAll(booksPanel.getView());
                btnBooks.setStyle(Styles.NAV_BTN_ACTIVE);
            }
            case "borrow" -> {
                borrowPanel.refresh();
                contentArea.getChildren().setAll(borrowPanel.getView());
                btnBorrow.setStyle(Styles.NAV_BTN_ACTIVE);
            }
            case "fines" -> {
                finesPanel.refresh();
                contentArea.getChildren().setAll(finesPanel.getView());
                btnFines.setStyle(Styles.NAV_BTN_ACTIVE);
            }
            case "reports" -> {
                if (!authService.isLibrarian()) return;
                reportsPanel.refresh();
                contentArea.getChildren().setAll(reportsPanel.getView());
                btnReports.setStyle(Styles.NAV_BTN_ACTIVE);
            }
            case "members" -> {
                if (!authService.isLibrarian()) return;
                contentArea.getChildren().setAll(membersPanel.getView());
                btnMembers.setStyle(Styles.NAV_BTN_ACTIVE);
            }
            case "profile" -> {
                profilePanel.refresh();
                contentArea.getChildren().setAll(profilePanel.getView());
                btnProfile.setStyle(Styles.NAV_BTN_ACTIVE);
            }
        }
    }

    // ══════════════════════════════════════════════════════════
    //  LOGOUT
    // ══════════════════════════════════════════════════════════
    private void handleLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Logout");
        confirm.setHeaderText(null);
        confirm.setContentText("Are you sure you want to logout?");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                authService.logout();
                new LoginScreen(stage).show();
            }
        });
    }
}