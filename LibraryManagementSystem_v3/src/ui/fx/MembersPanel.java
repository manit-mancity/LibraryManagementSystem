package ui.fx;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.User;
import service.AuthService;
import service.MemberService;

import java.util.ArrayList;

/**
 * ============================================================
 *  CLASS: MembersPanel  (JavaFX UI — Librarian only)
 * ============================================================
 *  Displays all registered users with:
 *  → Search bar (filter by name or email)
 *  → TableView of all members
 *  → Promote to Librarian / Demote to Member buttons
 *  → Delete member button
 *  → Member count badge
 * ============================================================
 */
public class MembersPanel {

    private final AuthService  authService;
    private final MemberService memberService;

    private TableView<User> table;
    private VBox            view;

    public MembersPanel(AuthService authService) {
        this.authService   = authService;
        this.memberService = new MemberService();
        buildView();
    }

    public VBox getView() {
        refreshTable();
        return view;
    }

    // ══════════════════════════════════════════════════════════
    //  BUILD VIEW
    // ══════════════════════════════════════════════════════════
    private void buildView() {
        view = new VBox(16);
        view.setPadding(new Insets(24));
        view.setStyle(Styles.ROOT_BG);
        view.getChildren().addAll(buildHeaderRow(), buildTableCard());
    }

    // ── Header: title + search + buttons ─────────────────────
    private HBox buildHeaderRow() {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(2);
        Label title = new Label("Members Management");
        title.setStyle(Styles.TITLE);
        Label sub = new Label("View and manage all registered library users");
        sub.setStyle(Styles.SUBTITLE);
        titleBox.getChildren().addAll(title, sub);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Search
        TextField search = new TextField();
        search.setPromptText("🔍  Search name or email...");
        search.setStyle(Styles.SEARCH_FIELD);
        search.textProperty().addListener((obs, old, val) -> filterTable(val.trim()));

        // Action buttons
        Button promoteBtn = new Button("⬆  Promote to Librarian");
        promoteBtn.setStyle(Styles.BTN_SUCCESS);

        Button demoteBtn = new Button("⬇  Demote to Member");
        demoteBtn.setStyle(Styles.BTN_SECONDARY);

        Button deleteBtn = new Button("🗑  Delete");
        deleteBtn.setStyle(Styles.BTN_DANGER);

        promoteBtn.setOnAction(e -> handleRoleChange("LIBRARIAN"));
        demoteBtn.setOnAction(e  -> handleRoleChange("MEMBER"));
        deleteBtn.setOnAction(e  -> handleDelete());

        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(promoteBtn, demoteBtn, deleteBtn);

        row.getChildren().addAll(titleBox, spacer, search, buttons);
        return row;
    }

    // ── Table card ────────────────────────────────────────────
    private VBox buildTableCard() {
        VBox card = new VBox(0);
        card.setStyle(Styles.CARD);
        VBox.setVgrow(card, Priority.ALWAYS);

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(10, 4, 4, 4));
        Label countLabel = new Label();
        countLabel.setStyle(Styles.SUBTITLE);

        refreshTable();
        countLabel.setText(table.getItems().size() + " user(s)");
        table.getItems().addListener(
                (javafx.collections.ListChangeListener<User>) c ->
                        countLabel.setText(table.getItems().size() + " user(s)")
        );

        statusBar.getChildren().add(countLabel);
        card.getChildren().addAll(table, statusBar);
        return card;
    }

    // ══════════════════════════════════════════════════════════
    //  TABLE COLUMNS
    // ══════════════════════════════════════════════════════════
    @SuppressWarnings("unchecked")
    private TableView<User> buildTable() {
        TableView<User> tv = new TableView<>();
        tv.setStyle(Styles.TABLE_STYLE);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(new Label("No users found."));

        // ID
        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("userId"));
        idCol.setMaxWidth(55);

        // Name
        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        // Email
        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Role — coloured badge
        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                User user = getTableView().getItems().get(getIndex());
                boolean isLib = "LIBRARIAN".equals(user.getRole());
                Label badge = new Label(user.getRole());
                badge.setStyle(
                        isLib
                                ? "-fx-background-color:#FEF3C7;-fx-text-fill:#92400E;" +
                                "-fx-font-size:11px;-fx-font-weight:bold;" +
                                "-fx-padding:3 10 3 10;-fx-background-radius:12;"
                                : "-fx-background-color:#EFF6FF;-fx-text-fill:#1D4ED8;" +
                                "-fx-font-size:11px;-fx-font-weight:bold;" +
                                "-fx-padding:3 10 3 10;-fx-background-radius:12;"
                );
                setGraphic(badge); setText(null);
            }
        });
        roleCol.setMaxWidth(120);

        tv.getColumns().addAll(idCol, nameCol, emailCol, roleCol);
        return tv;
    }

    // ══════════════════════════════════════════════════════════
    //  DATA
    // ══════════════════════════════════════════════════════════
    private void refreshTable() {
        ArrayList<User> users = memberService.getAllUsers();
        if (table != null) table.setItems(FXCollections.observableArrayList(users));
    }

    private void filterTable(String keyword) {
        if (keyword.isEmpty()) { refreshTable(); return; }
        String lower = keyword.toLowerCase();
        ArrayList<User> all = memberService.getAllUsers();
        var filtered = all.stream()
                .filter(u -> u.getName().toLowerCase().contains(lower)
                        || u.getEmail().toLowerCase().contains(lower))
                .toList();
        table.setItems(FXCollections.observableArrayList(filtered));
    }

    // ══════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════
    private void handleRoleChange(String newRole) {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a user from the table first.");
            return;
        }

        // Prevent changing your own role
        if (selected.getUserId() == authService.getCurrentUser().getUserId()) {
            showAlert(Alert.AlertType.WARNING, "Not Allowed",
                    "You cannot change your own role.");
            return;
        }

        String action = newRole.equals("LIBRARIAN") ? "promote" : "demote";
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Role Change");
        confirm.setHeaderText(null);
        confirm.setContentText(
                "Are you sure you want to " + action + " \"" +
                        selected.getName() + "\" to " + newRole + "?"
        );
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                String error = memberService.changeRole(selected.getUserId(), newRole);
                if (error == null) {
                    refreshTable();
                    showAlert(Alert.AlertType.INFORMATION, "Done",
                            selected.getName() + " is now a " + newRole + ".");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", error);
                }
            }
        });
    }

    private void handleDelete() {
        User selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a user to delete.");
            return;
        }
        if (selected.getUserId() == authService.getCurrentUser().getUserId()) {
            showAlert(Alert.AlertType.WARNING, "Not Allowed",
                    "You cannot delete your own account.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete User");
        confirm.setHeaderText("Delete \"" + selected.getName() + "\"?");
        confirm.setContentText("This will also delete all their transaction records.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                String error = memberService.deleteUser(selected.getUserId());
                if (error == null) {
                    refreshTable();
                    showAlert(Alert.AlertType.INFORMATION, "Deleted",
                            "User deleted successfully.");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", error);
                }
            }
        });
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        a.showAndWait();
    }
}