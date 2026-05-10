package com.mmu.manager;

import com.mmu.model.Hole;
import com.mmu.model.MemoryBlock;
import com.mmu.model.Segment;
import com.mmu.model.SegmentTable;
import com.mmu.strategy.AllocationStrategy;
import com.mmu.strategy.BestFitStrategy;
import java.util.*;

/**
 * Singleton memory manager handling allocation, deallocation, and coalescing.
 */
public class MemoryManager {
    private static MemoryManager instance;

    private List<Hole> freeHoles;
    private List<Hole> originalHoles;
    private Map<String, List<Segment>> allocated;
    private AllocationStrategy strategy;
    private int totalMemory;
    private int osSize = 0; // OS reserved memory size (set to 0 to disable)

    private MemoryManager() {
        this.freeHoles = new ArrayList<>();
        this.originalHoles = new ArrayList<>();
        this.allocated = new HashMap<>();
        this.strategy = new BestFitStrategy();
        this.totalMemory = 0;
    }

    /**
     * Gets the singleton instance.
     */
    public static synchronized MemoryManager getInstance() {
        if (instance == null) {
            instance = new MemoryManager();
        }
        return instance;
    }

    /**
     * Initializes the memory system with total size and initial holes.
     * IMPORTANT: Holes must not overlap with OS block (0 to osSize).
     */
    public void initialize(int totalMemory, List<Hole> holes) {
        this.totalMemory = totalMemory;
        this.freeHoles = new ArrayList<>();
        this.allocated.clear();

        // Validate and add holes - ensure they don't overlap with OS block
        for (Hole hole : holes) {
            if (hole.getStart() < osSize) {
                // Skip or adjust hole that overlaps with OS block
                int newStart = osSize;
                int overlap = osSize - hole.getStart();
                int newSize = hole.getSize() - overlap;

                if (newSize > 0) {
                    this.freeHoles.add(new Hole(newStart, newSize));
                }
            } else if (hole.getStart() + hole.getSize() <= totalMemory) {
                // Valid hole - add it
                this.freeHoles.add(hole);
            }
            // Else: hole extends beyond total memory, skip it
        }

        this.originalHoles = new ArrayList<>();
        for (Hole h : this.freeHoles) {
            this.originalHoles.add(new Hole(h.getStart(), h.getSize()));
        }
    }

    /**
     * Sets the allocation strategy.
     */
    public void setStrategy(AllocationStrategy strategy) {
        this.strategy = strategy;
    }

    /**
     * Allocates all segments of a process.
     * If any segment fails, rolls back all allocations.
     * Validates that segments don't exceed total memory or overlap with OS block.
     * @return true if allocation succeeded, false otherwise
     */
    public boolean allocate(com.mmu.model.Process process) {
        List<Segment> originalAllocated = new ArrayList<>();

        for (Segment segment : process.getSegments()) {
            Hole hole = strategy.findHole(freeHoles, segment.getSize());

            if (hole == null) {
                // Rollback
                for (Segment rollbackSegment : originalAllocated) {
                    freeHoles.add(new Hole(rollbackSegment.getBaseAddress(), rollbackSegment.getSize()));
                }
                coalesce();
                return false;
            }

            // Validate allocation doesn't exceed total memory
            int proposedEnd = hole.getStart() + segment.getSize();
            if (proposedEnd > totalMemory) {
                // Rollback
                for (Segment rollbackSegment : originalAllocated) {
                    freeHoles.add(new Hole(rollbackSegment.getBaseAddress(), rollbackSegment.getSize()));
                }
                coalesce();
                return false;
            }

            // Allocate segment
            segment.setBaseAddress(hole.getStart());
            segment.setLimit(segment.getSize());
            originalAllocated.add(segment);

            // Shrink or remove hole
            if (hole.getSize() == segment.getSize()) {
                freeHoles.remove(hole);
            } else {
                hole.setStart(hole.getStart() + segment.getSize());
                hole.setSize(hole.getSize() - segment.getSize());
            }
        }

        // Add to allocated table
        allocated.put(process.getPid(), new ArrayList<>(originalAllocated));
        return true;
    }

    /**
     * Deallocates all segments of a process.
     */
    public int deallocate(String pid) {
        if (!allocated.containsKey(pid)) {
            return -1;
        }

        List<Segment> segments = allocated.remove(pid);
        for (Segment segment : segments) {
            freeHoles.add(new Hole(segment.getBaseAddress(), segment.getSize()));
        }

        int beforeCount = freeHoles.size();
        coalesce();
        int afterCount = freeHoles.size();

        return beforeCount - afterCount;
    }

    /**
     * Coalesces adjacent free holes into larger blocks.
     * Handles edge cases and ensures holes remain valid.
     */
    public void coalesce() {
        if (freeHoles.size() <= 1) {
            return;
        }

        // Sort holes by start address
        freeHoles.sort(Comparator.comparingInt(Hole::getStart));

        // Merge adjacent holes - fixed to properly check adjacency
        for (int i = 0; i < freeHoles.size() - 1; i++) {
            Hole current = freeHoles.get(i);
            Hole next = freeHoles.get(i + 1);

            // Check if holes are adjacent (end of current == start of next)
            if (current.getStart() + current.getSize() == next.getStart()) {
                current.setSize(current.getSize() + next.getSize());
                freeHoles.remove(i + 1);
                i--; // Recheck this position in case multiple merges are needed
            }
        }
    }

    /**
     * Returns the current memory layout for visualization.
     * The entire range [0, totalMemory) is covered:
     *   - Holes are shown as HOLE blocks
     *   - Allocated segments are shown as ALLOCATED blocks
     *   - Everything else is shown as UNAVAILABLE (reserved / OS)
     */
    public List<MemoryBlock> getMemoryLayout() {
        // Collect all known regions (holes + allocated segments)
        List<MemoryBlock> knownBlocks = new ArrayList<>();

        // Add allocated segments
        for (String pid : allocated.keySet()) {
            for (Segment segment : allocated.get(pid)) {
                String label = pid + " : " + segment.getName();
                int start = segment.getBaseAddress();
                int end = start + segment.getSize();
                knownBlocks.add(new MemoryBlock(start, end, label, MemoryBlock.BlockType.ALLOCATED, pid));
            }
        }

        // Add holes
        for (Hole hole : freeHoles) {
            knownBlocks.add(new MemoryBlock(hole.getStart(), hole.getEnd(), "HOLE", MemoryBlock.BlockType.HOLE, null));
        }

        // Sort by start address
        knownBlocks.sort(Comparator.comparingInt(MemoryBlock::getStart));

        // Build full layout, filling gaps with UNAVAILABLE blocks
        List<MemoryBlock> layout = new ArrayList<>();
        int cursor = 0;

        for (MemoryBlock block : knownBlocks) {
            if (block.getStart() > cursor) {
                // Gap → Unavailable region
                layout.add(new MemoryBlock(cursor, block.getStart(), "Unavailable", MemoryBlock.BlockType.UNAVAILABLE, null));
            }
            layout.add(block);
            cursor = block.getEnd();
        }

        // Fill trailing gap if any
        if (cursor < totalMemory) {
            layout.add(new MemoryBlock(cursor, totalMemory, "Unavailable", MemoryBlock.BlockType.UNAVAILABLE, null));
        }

        return layout;
    }

    /**
     * Returns the segment table for a specific process.
     */
    public SegmentTable getSegmentTable(String pid) {
        SegmentTable table = new SegmentTable(pid);

        if (allocated.containsKey(pid)) {
            for (Segment segment : allocated.get(pid)) {
                table.addEntry(segment.getName(), segment.getBaseAddress(), segment.getLimit());
            }
        }

        return table;
    }

    /**
     * Returns all allocated PIDs.
     */
    public List<String> getAllocatedPIDs() {
        return new ArrayList<>(allocated.keySet());
    }

    /**
     * Returns the total memory size.
     */
    public int getTotalMemory() {
        return totalMemory;
    }

    /**
     * Returns the total free space.
     */
    public int getTotalFreeSpace() {
        return freeHoles.stream().mapToInt(Hole::getSize).sum();
    }

    /**
     * Returns the number of free holes.
     */
    public int getFreeHoleCount() {
        return freeHoles.size();
    }

    /**
     * Returns current holes.
     */
    public List<Hole> getFreeHoles() {
        return new ArrayList<>(freeHoles);
    }

    /**
     * Resets the memory manager.
     */
    public void reset() {
        freeHoles.clear();
        if (originalHoles != null) {
            originalHoles.clear();
        }
        allocated.clear();
        strategy = new BestFitStrategy();
        totalMemory = 0;
    }

    /**
     * Returns the original holes defined at initialization.
     */
    public List<Hole> getOriginalHoles() {
        return originalHoles != null ? new ArrayList<>(originalHoles) : new ArrayList<>();
    }

    /**
     * Validates the memory system state for consistency.
     * @return true if memory state is valid, false if there are issues
     */
    public boolean validateMemoryState() {
        // Check that total free space + allocated space + OS block = total memory
        int totalAllocated = 0;
        for (List<Segment> segments : allocated.values()) {
            for (Segment segment : segments) {
                totalAllocated += segment.getSize();
            }
        }

        int totalFree = freeHoles.stream().mapToInt(Hole::getSize).sum();
        int totalUsed = osSize + totalAllocated + totalFree;

        if (totalUsed > totalMemory) {
            System.err.println("ERROR: Memory allocation exceeds total memory! Used: " + totalUsed + ", Total: " + totalMemory);
            return false;
        }

        // Check for overlapping holes
        List<Hole> sortedHoles = new ArrayList<>(freeHoles);
        sortedHoles.sort(Comparator.comparingInt(Hole::getStart));

        for (int i = 0; i < sortedHoles.size() - 1; i++) {
            Hole current = sortedHoles.get(i);
            Hole next = sortedHoles.get(i + 1);

            if (current.getEnd() > next.getStart()) {
                System.err.println("ERROR: Overlapping holes detected!");
                return false;
            }
        }

        return true;
    }

    private static class AllocationEntry {
        String pid;
        Segment segment;

        AllocationEntry(String pid, Segment segment) {
            this.pid = pid;
            this.segment = segment;
        }
    }
}

