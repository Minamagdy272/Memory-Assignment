package com.mmu.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;

/**
 * Status bar for displaying operation results.
 */
public class StatusBar extends Label {
    private static final String SUCCESS_STYLE = "-fx-text-fill: #2e7d32; -fx-font-size: 11;";
    private static final String ERROR_STYLE = "-fx-text-fill: #d32f2f; -fx-font-size: 11;";
    private static final String INFO_STYLE = "-fx-text-fill: #1976d2; -fx-font-size: 11;";

    public StatusBar() {
        setPadding(new Insets(8));
        setBackground(new Background(new BackgroundFill(Color.web("#f5f5f5"),
                                     CornerRadii.EMPTY, Insets.EMPTY)));
        setText("Ready");
        setStyle(INFO_STYLE);
    }

    /**
     * Shows a success message.
     */
    public void showSuccess(String message) {
        setText(message);
        setStyle(SUCCESS_STYLE);
    }

    /**
     * Shows an error message.
     */
    public void showError(String message) {
        setText(message);
        setStyle(ERROR_STYLE);
    }

    /**
     * Shows an info message.
     */
    public void showInfo(String message) {
        setText(message);
        setStyle(INFO_STYLE);
    }
}

