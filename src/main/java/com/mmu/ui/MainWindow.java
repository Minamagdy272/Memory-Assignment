package com.mmu.ui;

import com.mmu.controller.MemoryController;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.MenuBar;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main application window for the Memory Allocation System.
 */
public class MainWindow extends Application {
    private MemoryController controller;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Memory Allocation System - Segmentation MMU Simulator");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(5));

        // Create UI components
        StatusBar statusBar = new StatusBar();
        MemoryMapCanvas canvas = new MemoryMapCanvas();
        RightPanel rightPanel = new RightPanel();
        ControlPanel controlPanel = new ControlPanel();

        // Create controller (now uses RightPanel instead of SegmentTablePanel)
        controller = new MemoryController(canvas, rightPanel, statusBar, controlPanel);
        controlPanel.setController(controller);

        // Create menu bar
        MenuBar menuBar = createMenuBar();
        root.setTop(menuBar);

        // Create main layout
        HBox centerLayout = new HBox(10);
        centerLayout.setPadding(new Insets(10));

        centerLayout.getChildren().addAll(controlPanel, canvas, rightPanel);
        HBox.setHgrow(canvas, Priority.ALWAYS);
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        root.setCenter(centerLayout);
        root.setBottom(statusBar);

        Scene scene = new Scene(root, 1400, 700);
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> System.exit(0));
        primaryStage.show();

        statusBar.showInfo("System ready. Enter memory details and click 'Initialize Setup'.");
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        // File menu
        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> System.exit(0));
        fileMenu.getItems().add(exitItem);

        // Help menu
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> showAbout());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, helpMenu);
        return menuBar;
    }

    private void showAbout() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION
        );
        alert.setTitle("About");
        alert.setHeaderText("Memory Allocation System v1.0");
        alert.setContentText(
            "Segmentation-based MMU Simulator\n\n" +
            "Features:\n" +
            "• Segmentation with Variable Partitioning\n" +
            "• First-Fit and Best-Fit allocation strategies\n" +
            "• Automatic hole coalescing on deallocation\n" +
            "• Visual memory map representation\n" +
            "• Real-time segment table display"
        );
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
