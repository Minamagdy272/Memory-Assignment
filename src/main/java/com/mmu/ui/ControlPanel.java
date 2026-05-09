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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.List;
import java.util.Optional;

/**
 * Control panel for user interactions.
 */
public class ControlPanel extends VBox {
    private TextField totalMemoryField;
    private RadioButton firstFitBtn;
    private RadioButton bestFitBtn;
    private Button allocateBtn;
    private Button deallocateBtn;
    private ComboBox<String> pidCombo;
    private MemoryController controller;

    public ControlPanel() {
        setPadding(new Insets(10));
        setSpacing(10);
        setStyle("-fx-border-color: #ccc; -fx-border-width: 1;");

        // Memory initialization section
        VBox memorySection = createMemorySection();

        // Strategy section
        VBox strategySection = createStrategySection();

        // Allocation section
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

        HBox totalBox = new HBox(10);
        totalMemoryField = new TextField();
        totalMemoryField.setPromptText("Total memory size");
        totalMemoryField.setText("1000");
        totalMemoryField.setPrefWidth(120);

        Button addHolesBtn = new Button("Add Holes");
        addHolesBtn.setOnAction(e -> onAddHoles());

        totalBox.getChildren().addAll(new Label("Total Memory:"), totalMemoryField, addHolesBtn);

        section.getChildren().addAll(title, totalBox);
        return section;
    }

    private VBox createMemoryInitializeSection() {
        VBox section = new VBox(8);
        Label title = new Label("Memory Setup");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");

        HBox totalBox = new HBox(10);
        totalMemoryField = new TextField();
        totalMemoryField.setPromptText("Total memory size");
        totalMemoryField.setText("1000");
        totalMemoryField.setPrefWidth(120);

        Button addHolesBtn = new Button("Add Holes");
        addHolesBtn.setOnAction(e -> onAddHoles());

        totalBox.getChildren().addAll(new Label("Total Memory:"), totalMemoryField, addHolesBtn);

        section.getChildren().addAll(title, totalBox);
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
        addProcessBtn.setOnAction(e -> onAddProcess());

        allocateBtn = new Button("Allocate");
        allocateBtn.setStyle("-fx-font-size: 11; -fx-padding: 8;");
        allocateBtn.setOnAction(e -> onAllocate());

        section.getChildren().addAll(title, addProcessBtn, allocateBtn);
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

    private void onAddHoles() {
        HoleFormDialog dialog = new HoleFormDialog();
        Optional<List<Hole>> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                int totalMemory = Integer.parseInt(totalMemoryField.getText().trim());
                if (controller != null) {
                    controller.onMemoryInitialize(totalMemory, result.get());
                }
            } catch (NumberFormatException e) {
                showAlert("Invalid memory size");
            }
        }
    }

    private void onAddProcess() {
        ProcessFormDialog dialog = new ProcessFormDialog();
        Optional<com.mmu.model.Process> result = dialog.showAndWait();
        result.ifPresent(process -> {
            if (controller != null) {
                controller.onAllocate(process);
            }
        });
    }

    private void onAllocate() {
        // Handled by onAddProcess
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

