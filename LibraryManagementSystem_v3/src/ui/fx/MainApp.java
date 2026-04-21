package ui.fx;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * ============================================================
 *  CLASS: MainApp  (JavaFX Entry Point)
 * ============================================================
 *  This replaces Main.java as the application launcher when
 *  using the JavaFX GUI.
 *
 *  How JavaFX works:
 *  → extend Application
 *  → override start(Stage) — this is called automatically
 *  → Stage = the window, Scene = what's inside the window
 * ============================================================
 */
public class MainApp extends Application {

    // Window dimensions
    public static final double WIDTH  = 1100;
    public static final double HEIGHT = 700;

    // ── Called by JavaFX runtime to launch the app ────────────
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("📖  Library Management System");
        primaryStage.setWidth(WIDTH);
        primaryStage.setHeight(HEIGHT);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        // Show the login screen first
        LoginScreen loginScreen = new LoginScreen(primaryStage);
        loginScreen.show();
    }

    // ── Main method — only needed when NOT using JavaFX launcher
    public static void main(String[] args) {
        launch(args);
    }
}
