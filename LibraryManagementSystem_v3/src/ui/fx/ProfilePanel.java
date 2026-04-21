package ui.fx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.User;
import service.AuthService;
import service.MemberService;

/**
 * ============================================================
 *  CLASS: ProfilePanel  (JavaFX UI)
 * ============================================================
 *  Shows the currently logged-in user's account details and
 *  allows them to update their name and change their password.
 *
 *  Layout:
 *  ┌────────────────────────────────────────┐
 *  │  Avatar + Name + Role badge            │  ← Profile card
 *  ├──────────────────┬─────────────────────┤
 *  │  Edit Profile    │  Change Password    │  ← Two side cards
 *  └──────────────────┴─────────────────────┘
 * ============================================================
 */
public class ProfilePanel {

    private final AuthService  authService;
    private final MemberService memberService;

    private VBox view;

    public ProfilePanel(AuthService authService) {
        this.authService   = authService;
        this.memberService = new MemberService();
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
        // Page title
        VBox titleBox = new VBox(2);
        Label title = new Label("My Profile");
        title.setStyle(Styles.TITLE);
        Label sub = new Label("View and update your account details");
        sub.setStyle(Styles.SUBTITLE);
        titleBox.getChildren().addAll(title, sub);

        // Two-column lower section
        HBox cards = new HBox(16);
        cards.getChildren().addAll(buildEditProfileCard(), buildChangePasswordCard());
        cards.getChildren().forEach(n -> HBox.setHgrow(n, Priority.ALWAYS));

        view.getChildren().addAll(titleBox, buildProfileBanner(), cards);
    }

    // ══════════════════════════════════════════════════════════
    //  PROFILE BANNER — avatar + info
    // ══════════════════════════════════════════════════════════
    private HBox buildProfileBanner() {
        HBox banner = new HBox(20);
        banner.setPadding(new Insets(24));
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 10, 0, 0, 2);"
        );

        User user = authService.getCurrentUser();

        // Avatar circle with initials
        StackPane avatar = new StackPane();
        avatar.setPrefSize(72, 72);
        avatar.setMinSize(72, 72);
        avatar.setStyle(
                "-fx-background-color: " + Styles.NAVY + ";" +
                        "-fx-background-radius: 36;"
        );
        String initials = getInitials(user.getName());
        Label initialsLabel = new Label(initials);
        initialsLabel.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: white;"
        );
        avatar.getChildren().add(initialsLabel);

        // Info section
        VBox info = new VBox(6);
        Label nameLbl = new Label(user.getName());
        nameLbl.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
        );
        Label emailLbl = new Label("✉  " + user.getEmail());
        emailLbl.setStyle(
                "-fx-font-size: 13px; -fx-font-family: 'Segoe UI';" +
                        "-fx-text-fill: " + Styles.TEXT_GREY + ";"
        );

        boolean isLib = "LIBRARIAN".equals(user.getRole());
        Label roleBadge = new Label(user.getRole());
        roleBadge.setStyle(
                (isLib
                        ? "-fx-background-color:#FEF3C7;-fx-text-fill:#92400E;"
                        : "-fx-background-color:#EFF6FF;-fx-text-fill:#1D4ED8;") +
                        "-fx-font-size:12px;-fx-font-weight:bold;" +
                        "-fx-padding:4 12 4 12;-fx-background-radius:12;"
        );

        info.getChildren().addAll(nameLbl, emailLbl, roleBadge);

        // Right side: user ID display
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox idBox = new VBox(4);
        idBox.setAlignment(Pos.CENTER_RIGHT);
        Label idLabel = new Label("Member ID");
        idLabel.setStyle(Styles.SUBTITLE);
        Label idValue = new Label("#" + String.format("%04d", user.getUserId()));
        idValue.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.NAVY + ";"
        );
        idBox.getChildren().addAll(idLabel, idValue);

        banner.getChildren().addAll(avatar, info, spacer, idBox);
        return banner;
    }

    // ══════════════════════════════════════════════════════════
    //  EDIT PROFILE CARD
    // ══════════════════════════════════════════════════════════
    private VBox buildEditProfileCard() {
        VBox card = new VBox(14);
        card.setStyle(Styles.CARD);

        Label heading = new Label("✏  Edit Profile");
        heading.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        User user = authService.getCurrentUser();

        Label nameLabel = new Label("Full Name");
        nameLabel.setStyle(Styles.LABEL);
        TextField nameField = new TextField(user.getName());
        nameField.setStyle(Styles.TEXT_FIELD);
        nameField.setPrefHeight(40);

        Label emailLabel = new Label("Email Address");
        emailLabel.setStyle(Styles.LABEL);
        TextField emailField = new TextField(user.getEmail());
        emailField.setStyle(Styles.TEXT_FIELD);
        emailField.setPrefHeight(40);

        Label resultLabel = new Label("");
        resultLabel.setStyle("-fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
        resultLabel.setVisible(false);

        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle(Styles.BTN_PRIMARY);
        saveBtn.setPrefWidth(Double.MAX_VALUE);
        saveBtn.setPrefHeight(38);
        saveBtn.setOnAction(e -> {
            String name  = nameField.getText().trim();
            String email = emailField.getText().trim();

            String error = memberService.updateProfile(
                    user.getUserId(), name, email
            );

            resultLabel.setVisible(true);
            if (error == null) {
                // Update the in-memory user object
                user.setName(name);
                user.setEmail(email);
                resultLabel.setText("✅  Profile updated successfully!");
                resultLabel.setStyle(
                        "-fx-font-size:12px;-fx-font-family:'Segoe UI';" +
                                "-fx-text-fill:" + Styles.SUCCESS + ";"
                );
            } else {
                resultLabel.setText("⚠  " + error);
                resultLabel.setStyle(
                        "-fx-font-size:12px;-fx-font-family:'Segoe UI';" +
                                "-fx-text-fill:" + Styles.DANGER + ";"
                );
            }
        });

        card.getChildren().addAll(
                heading,
                nameLabel, nameField,
                emailLabel, emailField,
                resultLabel, saveBtn
        );
        return card;
    }

    // ══════════════════════════════════════════════════════════
    //  CHANGE PASSWORD CARD
    // ══════════════════════════════════════════════════════════
    private VBox buildChangePasswordCard() {
        VBox card = new VBox(14);
        card.setStyle(Styles.CARD);

        Label heading = new Label("🔒  Change Password");
        heading.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-font-family: 'Segoe UI'; -fx-text-fill: " + Styles.TEXT_DARK + ";"
        );

        Label currentLabel = new Label("Current Password");
        currentLabel.setStyle(Styles.LABEL);
        PasswordField currentField = new PasswordField();
        currentField.setStyle(Styles.TEXT_FIELD);
        currentField.setPrefHeight(40);

        Label newLabel = new Label("New Password");
        newLabel.setStyle(Styles.LABEL);
        PasswordField newField = new PasswordField();
        newField.setStyle(Styles.TEXT_FIELD);
        newField.setPrefHeight(40);

        Label confirmLabel = new Label("Confirm New Password");
        confirmLabel.setStyle(Styles.LABEL);
        PasswordField confirmField = new PasswordField();
        confirmField.setStyle(Styles.TEXT_FIELD);
        confirmField.setPrefHeight(40);

        Label resultLabel = new Label("");
        resultLabel.setStyle("-fx-font-size: 12px; -fx-font-family: 'Segoe UI';");
        resultLabel.setVisible(false);

        Button changeBtn = new Button("Change Password");
        changeBtn.setStyle(Styles.BTN_SECONDARY);
        changeBtn.setPrefWidth(Double.MAX_VALUE);
        changeBtn.setPrefHeight(38);

        changeBtn.setOnAction(e -> {
            String current = currentField.getText();
            String newPass  = newField.getText();
            String confirm  = confirmField.getText();
            int userId = authService.getCurrentUser().getUserId();

            String error = memberService.changePassword(
                    userId, current, newPass, confirm
            );

            resultLabel.setVisible(true);
            if (error == null) {
                currentField.clear(); newField.clear(); confirmField.clear();
                resultLabel.setText("✅  Password changed successfully!");
                resultLabel.setStyle(
                        "-fx-font-size:12px;-fx-font-family:'Segoe UI';" +
                                "-fx-text-fill:" + Styles.SUCCESS + ";"
                );
            } else {
                resultLabel.setText("⚠  " + error);
                resultLabel.setStyle(
                        "-fx-font-size:12px;-fx-font-family:'Segoe UI';" +
                                "-fx-text-fill:" + Styles.DANGER + ";"
                );
            }
        });

        card.getChildren().addAll(
                heading,
                currentLabel, currentField,
                newLabel, newField,
                confirmLabel, confirmField,
                resultLabel, changeBtn
        );
        return card;
    }

    // ── Get first letters of first + last name ────────────────
    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) return String.valueOf(parts[0].charAt(0)).toUpperCase();
        return (String.valueOf(parts[0].charAt(0)) +
                String.valueOf(parts[parts.length-1].charAt(0))).toUpperCase();
    }
}