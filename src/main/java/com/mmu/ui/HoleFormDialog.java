package com.mmu.ui;

import com.mmu.model.Hole;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dialog for defining initial memory holes.
 */
public class HoleFormDialog extends Dialog<List<Hole>> {
    private VBox holeContainer;

    public HoleFormDialog() {
        setTitle("Add Memory Holes");
        setHeaderText("Enter starting address and size for each hole");

        // Create dialog content
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));

        holeContainer = new VBox(8);

        // Add initial rows
        addHoleRow();
        addHoleRow();

        ScrollPane scrollPane = new ScrollPane(holeContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(200);

        // Add button
        Button addHoleBtn = new Button("+ Add Hole");
        addHoleBtn.setOnAction(e -> addHoleRow());

        content.getChildren().addAll(
            new Label("Holes:"),
            scrollPane,
            addHoleBtn
        );

        getDialogPane().setContent(content);

        // Buttons
        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(okButton, cancelButton);

        setResultConverter(dialogButton -> {
            if (dialogButton == okButton) {
                return createHoles();
            }
            return null;
        });
    }

    private void addHoleRow() {
        HBox row = new HBox(10);
        row.setPadding(new Insets(5));

        TextField startField = new TextField();
        startField.setPromptText("Start address");
        startField.setPrefWidth(120);

        TextField sizeField = new TextField();
        sizeField.setPromptText("Size");
        sizeField.setPrefWidth(120);

        Button removeBtn = new Button("Remove");
        removeBtn.setOnAction(e -> holeContainer.getChildren().remove(row));

        row.getChildren().addAll(new Label("Start:"), startField, new Label("Size:"), sizeField, removeBtn);
        holeContainer.getChildren().add(row);
    }

    private List<Hole> createHoles() {
        List<Hole> holes = new ArrayList<>();

        for (javafx.scene.Node node : holeContainer.getChildren()) {
            if (node instanceof HBox) {
                HBox row = (HBox) node;
                TextField startField = (TextField) row.getChildren().get(1);
                TextField sizeField = (TextField) row.getChildren().get(3);

                String startStr = startField.getText().trim();
                String sizeStr = sizeField.getText().trim();

                if (!startStr.isEmpty() && !sizeStr.isEmpty()) {
                    try {
                        int start = Integer.parseInt(startStr);
                        int size = Integer.parseInt(sizeStr);
                        if (start >= 0 && size > 0) {
                            holes.add(new Hole(start, size));
                        }
                    } catch (NumberFormatException e) {
                        showAlert("Invalid hole parameters: " + startStr + ", " + sizeStr);
                        return null;
                    }
                }
            }
        }

        if (holes.isEmpty()) {
            showAlert("Must define at least one hole");
            return null;
        }

        return holes;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Input Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

