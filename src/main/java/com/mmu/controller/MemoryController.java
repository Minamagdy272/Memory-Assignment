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
    private RightPanel rightPanel;
    private StatusBar statusBar;
    private ControlPanel controlPanel;

    public MemoryController(MemoryMapCanvas canvas, RightPanel rightPanel,
                           StatusBar statusBar, ControlPanel controlPanel) {
        this.manager = MemoryManager.getInstance();
        this.canvas = canvas;
        this.rightPanel = rightPanel;
        this.statusBar = statusBar;
        this.controlPanel = controlPanel;

        // Wire up: when user selects a process in the RightPanel ComboBox,
        // update the segment table with that process's segments.
        rightPanel.setOnProcessSelected(() -> {
            String pid = rightPanel.getSelectedProcessId();
            if (pid != null && !pid.isEmpty()) {
                rightPanel.updateSegmentTable(manager.getSegmentTable(pid));
            } else {
                rightPanel.clearSegmentTable();
            }
        });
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
        // Redraw memory map
        canvas.draw(manager.getMemoryLayout(), manager.getTotalMemory());

        // Update Holes Table
        rightPanel.updateHolesTable(manager.getFreeHoles(), manager.getOriginalHoles());

        // Update process combo in RightPanel (segment table selector)
        rightPanel.updateProcessCombo(FXCollections.observableArrayList(manager.getAllocatedPIDs()));

        // Update deallocation combo in ControlPanel
        controlPanel.updatePidCombo(FXCollections.observableArrayList(manager.getAllocatedPIDs()));

        // Refresh segment table if a process is selected
        String selectedPid = rightPanel.getSelectedProcessId();
        if (selectedPid != null && !selectedPid.isEmpty()) {
            rightPanel.updateSegmentTable(manager.getSegmentTable(selectedPid));
        } else {
            rightPanel.clearSegmentTable();
        }
    }

    public MemoryManager getManager() {
        return manager;
    }
}
