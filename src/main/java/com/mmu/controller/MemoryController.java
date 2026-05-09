package com.mmu.controller;

import com.mmu.manager.MemoryManager;
import com.mmu.model.Hole;
import com.mmu.model.MemoryBlock;
import com.mmu.model.Segment;
import com.mmu.model.SegmentTable;
import com.mmu.strategy.AllocationStrategy;
import com.mmu.ui.*;
import javafx.collections.FXCollections;

/**
 * Controller that bridges GUI events and the memory manager.
 */
public class MemoryController {
    private MemoryManager manager;
    private MemoryMapCanvas canvas;
    private SegmentTablePanel tablePanel;
    private StatusBar statusBar;
    private ControlPanel controlPanel;

    public MemoryController(MemoryMapCanvas canvas, SegmentTablePanel tablePanel,
                           StatusBar statusBar, ControlPanel controlPanel) {
        this.manager = MemoryManager.getInstance();
        this.canvas = canvas;
        this.tablePanel = tablePanel;
        this.statusBar = statusBar;
        this.controlPanel = controlPanel;
    }

    /**
     * Initializes memory with total size and holes.
     */
    public void onMemoryInitialize(int totalMemory, java.util.List<Hole> holes) {
        manager.initialize(totalMemory, holes);
        statusBar.showSuccess("✓ Memory initialized (" + totalMemory + " units) — " + holes.size() + " hole(s) ready");
        refreshUI();
    }

    /**
     * Allocates a process.
     */
    public void onAllocate(com.mmu.model.Process process) {
        if (process == null || process.getSegmentCount() == 0) {
            statusBar.showError("❌ Invalid process");
            return;
        }

        if (manager.allocate(process)) {
            String strategyName = manager.getClass().getName().contains("Best") ? "Best-Fit" : "First-Fit";
            statusBar.showSuccess("✓ Process " + process.getPid() + " allocated successfully (" +
                                controlPanel.getSelectedStrategy().getStrategyName() + ")");
        } else {
            statusBar.showError("❌ Process " + process.getPid() + " does not fit — no suitable hole found");
        }

        refreshUI();
    }

    /**
     * Deallocates a process.
     */
    public void onDeallocate(String pid) {
        if (pid == null || pid.trim().isEmpty()) {
            statusBar.showError("❌ Invalid PID");
            return;
        }

        int mergedCount = manager.deallocate(pid);
        if (mergedCount >= 0) {
            statusBar.showSuccess("✓ Process " + pid + " deallocated — " + mergedCount + " hole(s) merged");
        } else {
            statusBar.showError("❌ PID not found");
        }

        refreshUI();
    }

    /**
     * Changes allocation strategy.
     */
    public void onStrategyChange(AllocationStrategy strategy) {
        manager.setStrategy(strategy);
        statusBar.showSuccess("✓ Strategy changed to " + strategy.getStrategyName());
    }

    /**
     * Refreshes all UI components.
     */
    public void refreshUI() {
        canvas.draw(manager.getMemoryLayout(), manager.getTotalMemory());

        String selectedPid = controlPanel.getSelectedPid();
        if (selectedPid != null && !selectedPid.isEmpty()) {
            tablePanel.update(manager.getSegmentTable(selectedPid));
        } else {
            tablePanel.clear();
        }

        controlPanel.updatePidCombo(FXCollections.observableArrayList(manager.getAllocatedPIDs()));
    }

    public MemoryManager getManager() {
        return manager;
    }
}

