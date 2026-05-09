module com.mmu {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.mmu.ui to javafx.fxml, javafx.graphics;
    opens com.mmu.model to javafx.base;

    exports com.mmu.ui;
    exports com.mmu.model;
    exports com.mmu.manager;
    exports com.mmu.controller;
    exports com.mmu.strategy;
}
