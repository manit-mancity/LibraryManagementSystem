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
 *  CLASS: RegisterScreen  (JavaFX UI)
 * ============================================================
 *  New member self-registration screen.
 *
 *  Layout: Same split-panel style as LoginScreen
 *  ┌──────────────────┬──────────────────────┐
 *  │  Left: Navy      │  Right: White card   │
 *  │  branding panel  │  registration form   │
 *  └──────────────────┴──────────────────────┘
 *
 *  Fields:
 *  → Full Name
 *  → Email Address
 *  → Password
 *  → Confirm Password
 *
 *  On success → auto-login → goes straight to dashboard
 *  Has "Back to Login" link at the bottom
 * ============================================================
 */
public class RegisterScreen {

    private final Stage       stage;
    private final AuthService authService;

    // Form fields
    private TextField     nameField;
    private TextField     emailField;
    private PasswordField passwordField;
    private PasswordField confirmField;
    private Label         errorLabel;
    private Label         successLabel;

    public RegisterScreen(Stage stage) {
        this.stage       = stage;
        this.authService = new AuthService();
    }

    // ── Build and show the registration screen ────────────────
    public void show() {
        HBox root = new HBox();
        root.setPrefSize(MainApp.WIDTH, MainApp.HEIGHT);
        root.getChildren().addAll(buildLeftPanel(), buildRightPanel());

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    // ══════════════════════════════════════════════════════════
    //  LEFT PANEL — navy branding
    // ══════════════════════════════════════════════════════════
    private VBox buildLeftPanel() {
        VBox panel = new VBox(16);
        panel.setPrefWidth(420);
        panel.setMinWidth(360);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(60));
        panel.setStyle("-fx-background-color: " + Styles.NAVY + ";");

        Label icon = new Label("👤");
        icon.setStyle("-fx-font-size: 64px;");

        Label title = new Label("Join LibraryMS");
        title.setStyle(
                "-fx-font-size: 30px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-text-fill: white;"
        );

        Label subtitle = new Label("Create your free member account");
        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-text-fill: #A0AEC0;"
        );

        Separator sep = new Separator();
        sep.setMaxWidth(80);
        VBox.setMargin(sep, new Insets(10, 0, 10, 0));

        // Member benefits list
        String[] benefits = {
                "📖  Browse the full book catalogue",
                "📥  Borrow up to 5 books at a time",
                "📅  14-day loan period per book",
                "📜  Track your personal borrow history",
                "🔔  See your overdue status at a glance"
        };

        VBox benefitList = new VBox(12);
        benefitList.setAlignment(Pos.CENTER_LEFT);
        for (String b : benefits) {
            Label lbl = new Label(b);
            lbl.setStyle(
                    "-fx-font-size: 13px;" +
                            "-fx-font-family: 'Segoe UI', sans-serif;" +
                            "-fx-text-fill: #CBD5E0;"
            );
            benefitList.getChildren().add(lbl);
        }

        // Note about role
        Label roleNote = new Label("ℹ  New accounts are registered as Members.\n   Contact a Librarian to upgrade access.");
        roleNote.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: #4A5568;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-wrap-text: true;"
        );
        VBox.setMargin(roleNote, new Insets(30, 0, 0, 0));

        panel.getChildren().addAll(
                icon, title, subtitle, sep,
                benefitList, roleNote
        );
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  RIGHT PANEL — registration form
    // ══════════════════════════════════════════════════════════
    private VBox buildRightPanel() {
        VBox panel = new VBox(0);
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: " + Styles.BG + ";");
        HBox.setHgrow(panel, Priority.ALWAYS);

        VBox card = new VBox(16);
        card.setMaxWidth(400);
        card.setPadding(new Insets(40, 40, 40, 40));
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.09), 20, 0, 0, 4);"
        );

        // ── Header ────────────────────────────────────────────
        Label heading = new Label("Create Account");
        heading.setStyle(
                "-fx-font-size: 24px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        Label subheading = new Label("Fill in your details below to register");
        subheading.setStyle(Styles.SUBTITLE);
        VBox.setMargin(subheading, new Insets(-6, 0, 6, 0));

        // ── Full Name field ───────────────────────────────────
        Label nameLabel = new Label("Full Name");
        nameLabel.setStyle(Styles.LABEL);
        nameField = new TextField();
        nameField.setPromptText("e.g. John Smith");
        nameField.setStyle(Styles.TEXT_FIELD);
        nameField.setPrefHeight(40);

        // ── Email field ───────────────────────────────────────
        Label emailLabel = new Label("Email Address");
        emailLabel.setStyle(Styles.LABEL);
        emailField = new TextField();
        emailField.setPromptText("you@example.com");
        emailField.setStyle(Styles.TEXT_FIELD);
        emailField.setPrefHeight(40);

        // ── Password field ────────────────────────────────────
        Label passLabel = new Label("Password");
        passLabel.setStyle(Styles.LABEL);
        passwordField = new PasswordField();
        passwordField.setPromptText("Minimum 6 characters");
        passwordField.setStyle(Styles.TEXT_FIELD);
        passwordField.setPrefHeight(40);

        // Live password strength indicator
        Label strengthLabel = new Label("");
        strengthLabel.setStyle("-fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        passwordField.textProperty().addListener((obs, old, newVal) -> {
            updatePasswordStrength(newVal, strengthLabel);
        });

        // ── Confirm Password field ────────────────────────────
        Label confirmLabel = new Label("Confirm Password");
        confirmLabel.setStyle(Styles.LABEL);
        confirmField = new PasswordField();
        confirmField.setPromptText("Re-enter your password");
        confirmField.setStyle(Styles.TEXT_FIELD);
        confirmField.setPrefHeight(40);

        // Live match indicator
        Label matchLabel = new Label("");
        matchLabel.setStyle("-fx-font-size: 11px; -fx-font-family: 'Segoe UI';");
        confirmField.textProperty().addListener((obs, old, newVal) -> {
            updatePasswordMatch(newVal, matchLabel);
        });

        // ── Error / Success labels ────────────────────────────
        errorLabel = new Label("");
        errorLabel.setStyle(
                "-fx-text-fill: " + Styles.DANGER + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-wrap-text: true;"
        );
        errorLabel.setVisible(false);
        errorLabel.setMaxWidth(320);

        successLabel = new Label("");
        successLabel.setStyle(
                "-fx-text-fill: " + Styles.SUCCESS + ";" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-font-weight: bold;"
        );
        successLabel.setVisible(false);

        // ── Register button ───────────────────────────────────
        Button registerBtn = new Button("Create My Account →");
        registerBtn.setStyle(Styles.BTN_PRIMARY);
        registerBtn.setPrefWidth(Double.MAX_VALUE);
        registerBtn.setPrefHeight(42);
        registerBtn.setOnAction(e -> handleRegister());

        // Allow Enter from confirm field to submit
        confirmField.setOnAction(e -> handleRegister());

        // ── Divider ───────────────────────────────────────────
        Separator sep = new Separator();
        VBox.setMargin(sep, new Insets(2, 0, 2, 0));

        // ── Back to Login link ────────────────────────────────
        HBox backRow = new HBox(6);
        backRow.setAlignment(Pos.CENTER);
        Label alreadyLabel = new Label("Already have an account?");
        alreadyLabel.setStyle(Styles.SUBTITLE);

        Button loginLink = new Button("Sign In");
        loginLink.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: " + Styles.AMBER + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI';" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0;" +
                        "-fx-border-width: 0;"
        );
        loginLink.setOnAction(e -> goToLogin());
        backRow.getChildren().addAll(alreadyLabel, loginLink);

        card.getChildren().addAll(
                heading, subheading,
                nameLabel, nameField,
                emailLabel, emailField,
                passLabel, passwordField, strengthLabel,
                confirmLabel, confirmField, matchLabel,
                errorLabel, successLabel,
                registerBtn,
                sep, backRow
        );

        panel.getChildren().add(card);
        return panel;
    }

    // ══════════════════════════════════════════════════════════
    //  REGISTER HANDLER
    // ══════════════════════════════════════════════════════════
    private void handleRegister() {
        // Hide previous messages
        errorLabel.setVisible(false);
        successLabel.setVisible(false);

        String name     = nameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = passwordField.getText();
        String confirm  = confirmField.getText();

        // Delegate validation + DB insert to AuthService
        String error = authService.register(name, email, password, confirm);

        if (error != null) {
            // Show error and stop
            errorLabel.setText("⚠  " + error);
            errorLabel.setVisible(true);
            return;
        }

        // ── Success! Show message then auto-login ─────────────
        successLabel.setText("✅  Account created! Logging you in...");
        successLabel.setVisible(true);

        // Auto-login with the new credentials
        boolean loggedIn = authService.login(email, password);
        if (loggedIn) {
            // Small delay so user sees the success message
            javafx.animation.PauseTransition pause =
                    new javafx.animation.PauseTransition(
                            javafx.util.Duration.seconds(1.2)
                    );
            pause.setOnFinished(e -> {
                MainDashboard dashboard = new MainDashboard(stage, authService);
                dashboard.show();
            });
            pause.play();
        } else {
            // Fallback: go to login screen manually
            goToLogin();
        }
    }

    // ══════════════════════════════════════════════════════════
    //  PASSWORD STRENGTH INDICATOR
    // ══════════════════════════════════════════════════════════
    private void updatePasswordStrength(String password, Label label) {
        if (password.isEmpty()) {
            label.setText("");
            return;
        }

        int score = 0;
        if (password.length() >= 6)  score++;
        if (password.length() >= 10) score++;
        if (password.matches(".*[A-Z].*")) score++;   // Has uppercase
        if (password.matches(".*[0-9].*")) score++;   // Has digit
        if (password.matches(".*[!@#$%^&*].*")) score++; // Has symbol

        switch (score) {
            case 0, 1 -> { label.setText("Strength: Weak ●○○"); label.setStyle("-fx-font-size:11px; -fx-text-fill:#EF4444; -fx-font-family:'Segoe UI';"); }
            case 2, 3 -> { label.setText("Strength: Fair ●●○"); label.setStyle("-fx-font-size:11px; -fx-text-fill:#F59E0B; -fx-font-family:'Segoe UI';"); }
            default   -> { label.setText("Strength: Strong ●●●"); label.setStyle("-fx-font-size:11px; -fx-text-fill:#22C55E; -fx-font-family:'Segoe UI';"); }
        }
    }

    // ══════════════════════════════════════════════════════════
    //  PASSWORD MATCH INDICATOR
    // ══════════════════════════════════════════════════════════
    private void updatePasswordMatch(String confirm, Label label) {
        if (confirm.isEmpty()) { label.setText(""); return; }

        if (confirm.equals(passwordField.getText())) {
            label.setText("✅  Passwords match");
            label.setStyle("-fx-font-size:11px; -fx-text-fill:#22C55E; -fx-font-family:'Segoe UI';");
        } else {
            label.setText("❌  Passwords do not match");
            label.setStyle("-fx-font-size:11px; -fx-text-fill:#EF4444; -fx-font-family:'Segoe UI';");
        }
    }

    // ── Navigate back to login screen ─────────────────────────
    private void goToLogin() {
        LoginScreen login = new LoginScreen(stage);
        login.show();
    }
}