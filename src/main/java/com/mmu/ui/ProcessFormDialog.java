package com.mmu.ui;

import com.mmu.model.Process;
import com.mmu.model.Segment;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.util.Optional;

/**
 * Dialog for creating a new process with segments.
 */
public class ProcessFormDialog extends Dialog<Process> {
    private TextField pidField;
    private VBox segmentContainer;

    public ProcessFormDialog() {
        setTitle("Add Process");
        setHeaderText("Enter process ID and segments");

        // Create dialog content
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));

        // PID field
        HBox pidBox = new HBox(10);
        pidBox.getChildren().addAll(
            new Label("Process ID:"),
            pidField = new TextField()
        );
        pidField.setText("P1");
        pidField.setPrefWidth(150);

        // Segment container
        Label segLabel = new Label("Segments:");
        segLabel.setStyle("-fx-font-weight: bold;");
        segmentContainer = new VBox(8);

        // Add first empty rows
        addSegmentRow();
        addSegmentRow();

        ScrollPane scrollPane = new ScrollPane(segmentContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(200);

        // Add button
        Button addSegBtn = new Button("+ Add Segment");
        addSegBtn.setOnAction(e -> addSegmentRow());

        content.getChildren().addAll(
            pidBox,
            segLabel,
            scrollPane,
            addSegBtn
        );

        getDialogPane().setContent(content);

        // Buttons
        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(okButton, cancelButton);

        setResultConverter(dialogButton -> {
            if (dialogButton == okButton) {
                return createProcess();
            }
            return null;
        });
    }

    private void addSegmentRow() {
        HBox row = new HBox(10);
        row.setPadding(new Insets(5));

        TextField nameField = new TextField();
        nameField.setPromptText("Segment name (e.g., Code)");
        nameField.setPrefWidth(150);

        TextField sizeField = new TextField();
        sizeField.setPromptText("Size");
        sizeField.setPrefWidth(80);

        Button removeBtn = new Button("Remove");
        removeBtn.setOnAction(e -> segmentContainer.getChildren().remove(row));

        row.getChildren().addAll(nameField, sizeField, removeBtn);
        try {
            HBox.setHgrow(nameField, Priority.ALWAYS);
        } catch (Exception e) {
            // Ignore
        }
        segmentContainer.getChildren().add(row);
    }

    private Process createProcess() {
        String pid = pidField.getText().trim();
        if (pid.isEmpty()) {
            showAlert("Process ID cannot be empty");
            return null;
        }

        Process process = new Process(pid);

        for (javafx.scene.Node node : segmentContainer.getChildren()) {
            if (node instanceof HBox) {
                HBox row = (HBox) node;
                TextField nameField = (TextField) row.getChildren().get(0);
                TextField sizeField = (TextField) row.getChildren().get(1);

                String name = nameField.getText().trim();
                String sizeStr = sizeField.getText().trim();

                if (!name.isEmpty() && !sizeStr.isEmpty()) {
                    try {
                        int size = Integer.parseInt(sizeStr);
                        if (size > 0) {
                            process.addSegment(new Segment(name, size));
                        }
                    } catch (NumberFormatException e) {
                        showAlert("Invalid size: " + sizeStr);
                        return null;
                    }
                }
            }
        }

        if (process.getSegmentCount() == 0) {
            showAlert("Process must have at least one segment");
            return null;
        }

        return process;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Input Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

