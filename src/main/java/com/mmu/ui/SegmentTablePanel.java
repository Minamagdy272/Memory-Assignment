package com.mmu.ui;

import com.mmu.model.SegmentTable;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Panel for displaying the segment table of allocated processes.
 */
public class SegmentTablePanel extends VBox {
    private Label titleLabel;
    private TableView<SegmentTableRow> table;

    public SegmentTablePanel() {
        setPadding(new Insets(10));
        setSpacing(10);
        setStyle("-fx-border-color: #ccc; -fx-border-width: 1;");

        titleLabel = new Label("Segment Table");
        titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        table = new TableView<>();
        setupTable();

        getChildren().addAll(titleLabel, table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private void setupTable() {
        TableColumn<SegmentTableRow, String> nameCol = new TableColumn<>("Segment Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("segmentName"));
        nameCol.setPrefWidth(100);

        TableColumn<SegmentTableRow, Integer> baseCol = new TableColumn<>("Base Address");
        baseCol.setCellValueFactory(new PropertyValueFactory<>("baseAddress"));
        baseCol.setPrefWidth(100);

        TableColumn<SegmentTableRow, Integer> limitCol = new TableColumn<>("Limit");
        limitCol.setCellValueFactory(new PropertyValueFactory<>("limit"));
        limitCol.setPrefWidth(100);

        table.getColumns().addAll(nameCol, baseCol, limitCol);
    }

    /**
     * Updates the segment table with entries from a SegmentTable.
     */
    public void update(SegmentTable segmentTable) {
        if (segmentTable == null) {
            clear();
            return;
        }

        table.getItems().clear();
        titleLabel.setText("Segment Table - PID: " + segmentTable.getPid());

        for (SegmentTable.SegmentEntry entry : segmentTable.getEntries()) {
            table.getItems().add(new SegmentTableRow(
                entry.getSegmentName(),
                entry.getBaseAddress(),
                entry.getLimit()
            ));
        }
    }

    /**
     * Clears the segment table.
     */
    public void clear() {
        table.getItems().clear();
        titleLabel.setText("Segment Table");
    }

    /**
     * Table row data class.
     */
    public static class SegmentTableRow {
        private String segmentName;
        private int baseAddress;
        private int limit;

        public SegmentTableRow(String segmentName, int baseAddress, int limit) {
            this.segmentName = segmentName;
            this.baseAddress = baseAddress;
            this.limit = limit;
        }

        public String getSegmentName() {
            return segmentName;
        }

        public int getBaseAddress() {
            return baseAddress;
        }

        public int getLimit() {
            return limit;
        }
    }
}

