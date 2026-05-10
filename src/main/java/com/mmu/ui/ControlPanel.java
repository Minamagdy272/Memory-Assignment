package com.mmu.ui;

import com.mmu.controller.MemoryController;
import com.mmu.model.Hole;
import com.mmu.strategy.AllocationStrategy;
import com.mmu.strategy.BestFitStrategy;
import com.mmu.strategy.FirstFitStrategy;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Control panel for user interactions.
 */
public class ControlPanel extends VBox {
    private TextField totalMemoryField;
    private RadioButton firstFitBtn;
    private RadioButton bestFitBtn;
    private Button deallocateBtn;
    private ComboBox<String> pidCombo;
    private MemoryController controller;

    // Inline hole fields
    private TextField[] holeStartFields;
    private TextField[] holeSizeFields;
    private static final int HOLE_ROW_COUNT = 3;

    public ControlPanel() {
        setPadding(new Insets(10));
        setSpacing(10);
        setStyle("-fx-border-color: #ccc; -fx-border-width: 1;");
        setPrefWidth(280);

        // Memory initialization section with inline holes
        VBox memorySection = createMemorySection();

        // Strategy section
        VBox strategySection = createStrategySection();

        // Allocation section (no separate Allocate button)
        VBox allocationSection = createAllocationSection();

        // Deallocation section
        VBox deallocationSection = createDeallocationSection();

        getChildren().addAll(memorySection, new Separator(), strategySection,
                            new Separator(), allocationSection, new Separator(), deallocationSection);
    }

    private VBox createMemorySection() {
        VBox section = new VBox(8);
        Label title = new Label("Memory Setup");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        // Total Memory row
        HBox totalBox = new HBox(10);
        totalMemoryField = new TextField();
        totalMemoryField.setPromptText("Enter total memory size");
        totalMemoryField.setPrefWidth(140);
        // No default value — starts empty
        totalBox.getChildren().addAll(new Label("Total Memory:"), totalMemoryField);

        // Holes subsection
        Label holesTitle = new Label("Holes:");
        holesTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 11;");

        holeStartFields = new TextField[HOLE_ROW_COUNT];
        holeSizeFields = new TextField[HOLE_ROW_COUNT];

        GridPane holesGrid = new GridPane();
        holesGrid.setHgap(8);
        holesGrid.setVgap(6);
        holesGrid.setPadding(new Insets(4, 0, 4, 0));

        // Header row
        holesGrid.add(new Label(""), 0, 0);
        Label startHeader = new Label("Start");
        startHeader.setStyle("-fx-font-size: 10; -fx-text-fill: #666;");
        holesGrid.add(startHeader, 1, 0);
        Label sizeHeader = new Label("Size");
        sizeHeader.setStyle("-fx-font-size: 10; -fx-text-fill: #666;");
        holesGrid.add(sizeHeader, 2, 0);

        for (int i = 0; i < HOLE_ROW_COUNT; i++) {
            Label holeLabel = new Label("H" + (i + 1));
            holeLabel.setStyle("-fx-font-weight: bold;");

            holeStartFields[i] = new TextField();
            holeStartFields[i].setPromptText("Start");
            holeStartFields[i].setPrefWidth(80);

            holeSizeFields[i] = new TextField();
            holeSizeFields[i].setPromptText("Size");
            holeSizeFields[i].setPrefWidth(80);

            holesGrid.add(holeLabel, 0, i + 1);
            holesGrid.add(holeStartFields[i], 1, i + 1);
            holesGrid.add(holeSizeFields[i], 2, i + 1);
        }

        // Initialize Setup button
        Button initSetupBtn = new Button("Initialize Setup");
        initSetupBtn.setStyle("-fx-font-size: 11; -fx-padding: 8 16;");
        initSetupBtn.setMaxWidth(Double.MAX_VALUE);
        initSetupBtn.setOnAction(e -> onInitializeSetup());

        section.getChildren().addAll(title, totalBox, holesTitle, holesGrid, initSetupBtn);
        return section;
    }

    private VBox createStrategySection() {
        VBox section = new VBox(8);
        Label title = new Label("Allocation Strategy");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        ToggleGroup group = new ToggleGroup();
        firstFitBtn = new RadioButton("First-Fit");
        firstFitBtn.setToggleGroup(group);
        bestFitBtn = new RadioButton("Best-Fit");
        bestFitBtn.setToggleGroup(group);
        bestFitBtn.setSelected(true);

        firstFitBtn.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal && controller != null) {
                controller.onStrategyChange(new FirstFitStrategy());
            }
        });

        bestFitBtn.selectedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal && controller != null) {
                controller.onStrategyChange(new BestFitStrategy());
            }
        });

        section.getChildren().addAll(title, firstFitBtn, bestFitBtn);
        return section;
    }

    private VBox createAllocationSection() {
        VBox section = new VBox(8);
        Label title = new Label("Allocate Process");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        Button addProcessBtn = new Button("Add Process");
        addProcessBtn.setStyle("-fx-font-size: 11; -fx-padding: 8 16;");
        addProcessBtn.setMaxWidth(Double.MAX_VALUE);
        addProcessBtn.setOnAction(e -> onAddProcess());

        // No separate Allocate button — allocation happens automatically on Add Process

        section.getChildren().addAll(title, addProcessBtn);
        return section;
    }

    private VBox createDeallocationSection() {
        VBox section = new VBox(8);
        Label title = new Label("Deallocate Process");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        HBox pidBox = new HBox(10);
        pidCombo = new ComboBox<>();
        pidCombo.setPrefWidth(120);

        deallocateBtn = new Button("Deallocate");
        deallocateBtn.setStyle("-fx-font-size: 11; -fx-padding: 8;");
        deallocateBtn.setOnAction(e -> onDeallocate());

        pidBox.getChildren().addAll(new Label("Process:"), pidCombo, deallocateBtn);

        section.getChildren().addAll(title, pidBox);
        return section;
    }

    public void setController(MemoryController controller) {
        this.controller = controller;
    }

    public String getSelectedPid() {
        return pidCombo.getValue();
    }

    public void updatePidCombo(ObservableList<String> pids) {
        String current = pidCombo.getValue();
        pidCombo.setItems(pids);
        if (pids.contains(current)) {
            pidCombo.setValue(current);
        } else if (!pids.isEmpty()) {
            pidCombo.setValue(pids.get(0));
        }
    }

    public AllocationStrategy getSelectedStrategy() {
        if (firstFitBtn.isSelected()) {
            return new FirstFitStrategy();
        }
        return new BestFitStrategy();
    }

    /**
     * Reads the inline hole rows and total memory, then initializes memory.
     */
    private void onInitializeSetup() {
        // Parse total memory
        String totalStr = totalMemoryField.getText().trim();
        if (totalStr.isEmpty()) {
            showAlert("Please enter the total memory size.");
            return;
        }

        int totalMemory;
        try {
            totalMemory = Integer.parseInt(totalStr);
            if (totalMemory <= 0) {
                showAlert("Total memory must be a positive number.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert("Invalid total memory value.");
            return;
        }

        // Parse hole rows
        List<Hole> holes = new ArrayList<>();
        for (int i = 0; i < HOLE_ROW_COUNT; i++) {
            String startStr = holeStartFields[i].getText().trim();
            String sizeStr = holeSizeFields[i].getText().trim();

            // Skip completely empty rows
            if (startStr.isEmpty() && sizeStr.isEmpty()) {
                continue;
            }

            // Both fields must be filled if one is
            if (startStr.isEmpty() || sizeStr.isEmpty()) {
                showAlert("H" + (i + 1) + ": Both Start and Size are required.");
                return;
            }

            try {
                int start = Integer.parseInt(startStr);
                int size = Integer.parseInt(sizeStr);

                if (start < 0) {
                    showAlert("H" + (i + 1) + ": Start address cannot be negative.");
                    return;
                }
                if (size <= 0) {
                    showAlert("H" + (i + 1) + ": Size must be positive.");
                    return;
                }
                if (start + size > totalMemory) {
                    showAlert("H" + (i + 1) + ": Hole exceeds total memory.");
                    return;
                }

                holes.add(new Hole(start, size));
            } catch (NumberFormatException e) {
                showAlert("H" + (i + 1) + ": Invalid number format.");
                return;
            }
        }

        if (holes.isEmpty()) {
            showAlert("Please define at least one hole.");
            return;
        }

        if (controller != null) {
            controller.onMemoryInitialize(totalMemory, holes);
        }
    }

    /**
     * Opens the process dialog, then auto-allocates immediately.
     */
    private void onAddProcess() {
        ProcessFormDialog dialog = new ProcessFormDialog();
        Optional<com.mmu.model.Process> result = dialog.showAndWait();
        result.ifPresent(process -> {
            if (controller != null) {
                controller.onAllocate(process);
            }
        });
    }

    private void onDeallocate() {
        String pid = pidCombo.getValue();
        if (pid != null && controller != null) {
            controller.onDeallocate(pid);
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Input Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
