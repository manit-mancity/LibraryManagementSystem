package ui.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import service.AuthService;

/**
 * ============================================================
 *  CLASS: LoginScreen  (JavaFX UI)
 * ============================================================
 *  The first screen shown when the application launches.
 *
 *  Layout: Split panel design
 *  ┌──────────────────┬──────────────────┐
 *  │                  │                  │
 *  │   Left: Navy     │  Right: White    │
 *  │   branding panel │  login form      │
 *  │                  │                  │
 *  └──────────────────┴──────────────────┘
 * ============================================================
 */
public class LoginScreen {

    private final Stage       stage;
    private final AuthService authService;

    // Form fields (declared here so event handlers can access them)
    private TextField     emailField;
    private PasswordField passwordField;
    private Label         errorLabel;

    public LoginScreen(Stage stage) {
        this.stage       = stage;
        this.authService = new AuthService();
    }

    // ── Build and show the login screen ──────────────────────
    public void show() {
        // Root: horizontal split (left panel + right panel)
        HBox root = new HBox();
        root.setPrefSize(MainApp.WIDTH, MainApp.HEIGHT);

        root.getChildren().addAll(buildLeftPanel(), buildRightPanel());

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    // ══════════════════════════════════════════════════════════
    //  LEFT PANEL — navy branding side
    // ══════════════════════════════════════════════════════════
    private VBox buildLeftPanel() {
        VBox panel = new VBox(16);
        panel.setPrefWidth(420);
        panel.setMinWidth(360);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(60));
        panel.setStyle("-fx-background-color: " + Styles.NAVY + ";");

        // Big book emoji icon
        Label icon = new Label("📚");
        icon.setStyle("-fx-font-size: 64px;");

        // App name
        Label appName = new Label("LibraryMS");
        appName.setStyle(
                "-fx-font-size: 34px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-text-fill: white;"
        );

        // Tagline
        Label tagline = new Label("Library Management System");
        tagline.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-text-fill: #A0AEC0;"
        );

        // Decorative divider line
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #2D4060;");
        sep.setPrefWidth(80);
        sep.setMaxWidth(80);
        VBox.setMargin(sep, new Insets(10, 0, 10, 0));

        // Feature list
        String[] features = {
                "📖  Manage your book collection",
                "🔄  Track borrows & returns",
                "📊  View library reports",
                "👥  Role-based access control"
        };

        VBox featureList = new VBox(10);
        featureList.setAlignment(Pos.CENTER_LEFT);
        for (String f : features) {
            Label feat = new Label(f);
            feat.setStyle(
                    "-fx-font-size: 13px;" +
                            "-fx-font-family: 'Segoe UI', sans-serif;" +
                            "-fx-text-fill: #CBD5E0;"
            );
            featureList.getChildren().add(feat);
        }

        // Version label at bottom
        Label version = new Label("v2.0  •  Java OOP + JDBC + MySQL");
        version.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: #4A5568;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;"
        );
        VBox.setMargin(version, new Insets(40, 0, 0, 0));

        panel.getChildren().addAll(
                icon, appName, tagline, sep,
                featureList, version
        );
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  RIGHT PANEL — white login form
    // ══════════════════════════════════════════════════════════
    private VBox buildRightPanel() {
        VBox panel = new VBox(0);
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: " + Styles.BG + ";");
        HBox.setHgrow(panel, Priority.ALWAYS);

        // White card containing the form
        VBox card = new VBox(18);
        card.setMaxWidth(380);
        card.setPadding(new Insets(44, 40, 44, 40));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.09), 20, 0, 0, 4);"
        );

        // ── Card header ───────────────────────────────────────
        Label welcomeBack = new Label("Welcome back");
        welcomeBack.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        Label subtitle = new Label("Sign in to your library account");
        subtitle.setStyle(Styles.SUBTITLE);
        VBox.setMargin(subtitle, new Insets(-8, 0, 8, 0));

        // ── Email field ───────────────────────────────────────
        Label emailLabel = new Label("Email address");
        emailLabel.setStyle(Styles.LABEL);

        emailField = new TextField();
        emailField.setPromptText("you@library.com");
        emailField.setStyle(Styles.TEXT_FIELD);
        emailField.setPrefHeight(40);
        emailField.setText("alice@library.com");   // Pre-fill for demo convenience

        // ── Password field ────────────────────────────────────
        Label passLabel = new Label("Password");
        passLabel.setStyle(Styles.LABEL);

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle(Styles.TEXT_FIELD);
        passwordField.setPrefHeight(40);
        passwordField.setText("admin123");          // Pre-fill for demo convenience

        // ── Error message label (hidden until error occurs) ───
        errorLabel = new Label("");
        errorLabel.setStyle(
                "-fx-text-fill: " + Styles.DANGER + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;"
        );
        errorLabel.setVisible(false);

        // ── Login button ──────────────────────────────────────
        Button loginBtn = new Button("Sign In →");
        loginBtn.setStyle(Styles.BTN_PRIMARY);
        loginBtn.setPrefWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(42);
        loginBtn.setOnAction(e -> handleLogin());

        // Allow pressing Enter to log in from password field
        passwordField.setOnAction(e -> handleLogin());
        emailField.setOnAction(e -> passwordField.requestFocus());

        // ── Demo credentials hint ─────────────────────────────
        Separator sep = new Separator();
        VBox.setMargin(sep, new Insets(4, 0, 4, 0));

        Label hint = new Label("Demo — Librarian: alice@library.com / admin123\n" +
                "Demo — Member:    bob@library.com / member123");
        hint.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: " + Styles.TEXT_GREY + ";" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-text-alignment: center;"
        );
        hint.setTextAlignment(TextAlignment.CENTER);
        hint.setWrapText(true);

        // ── Register link ─────────────────────────────────────
        Separator sep2 = new Separator();
        VBox.setMargin(sep2, new Insets(4, 0, 4, 0));

        HBox registerRow = new HBox(6);
        registerRow.setAlignment(Pos.CENTER);
        Label noAccount = new Label("New to LibraryMS?");
        noAccount.setStyle(Styles.SUBTITLE);

        Button registerLink = new Button("Create an account");
        registerLink.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + Styles.AMBER + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0;" +
                        "-fx-border-width: 0;"
        );
        registerLink.setOnAction(e -> {
            RegisterScreen register = new RegisterScreen(stage);
            register.show();
        });
        registerRow.getChildren().addAll(noAccount, registerLink);

        card.getChildren().addAll(
                welcomeBack, subtitle,
                emailLabel, emailField,
                passLabel, passwordField,
                errorLabel,
                loginBtn,
                sep, hint,
                sep2, registerRow
        );

        panel.getChildren().add(card);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  LOGIN HANDLER
    // ══════════════════════════════════════════════════════════
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Please enter both email and password.");
            return;
        }

        boolean success = authService.login(email, password);

        if (success) {
            // Transition to the main dashboard
            MainDashboard dashboard = new MainDashboard(stage, authService);
            dashboard.show();
        } else {
            showError("Invalid email or password. Please try again.");
            passwordField.clear();
            passwordField.requestFocus();
        }
    }

    private void showError(String message) {
        errorLabel.setText("⚠  " + message);
        errorLabel.setVisible(true);
    }
}