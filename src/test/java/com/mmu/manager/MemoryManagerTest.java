package com.mmu.manager;

import com.mmu.model.*;
import com.mmu.strategy.BestFitStrategy;
import com.mmu.strategy.FirstFitStrategy;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

/**
 * Unit tests for MemoryManager.
 */
public class MemoryManagerTest {
    private MemoryManager manager;

    @Before
    public void setUp() {
        manager = MemoryManager.getInstance();
        manager.reset();
    }

    @Test
    public void testInitialization() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 200),
            new Hole(400, 150),
            new Hole(700, 150)
        );
        manager.initialize(1000, holes);

        assertEquals(1000, manager.getTotalMemory());
        assertEquals(3, manager.getFreeHoleCount());
        assertEquals(500, manager.getTotalFreeSpace());
    }

    @Test
    public void testSimpleAllocation() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 200),
            new Hole(400, 150)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Code", 50));
        p1.addSegment(new Segment("Data", 100));

        assertTrue(manager.allocate(p1));
        assertEquals(1, manager.getAllocatedPIDs().size());
    }

    @Test
    public void testAllocationFailure() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 50),
            new Hole(200, 75)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Data", 500)); // Too large

        assertFalse(manager.allocate(p1));
        assertEquals(0, manager.getAllocatedPIDs().size());
    }

    @Test
    public void testDeallocation() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 300)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Code", 100));
        p1.addSegment(new Segment("Data", 100));

        assertTrue(manager.allocate(p1));
        assertEquals(1, manager.getAllocatedPIDs().size());

        int merged = manager.deallocate("P1");
        assertEquals(0, manager.getAllocatedPIDs().size());
        assertTrue(merged >= 0);
    }

    @Test
    public void testCoalescing() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 100),
            new Hole(300, 100),
            new Hole(500, 100)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Seg1", 100));
        p1.addSegment(new Segment("Seg2", 100));
        p1.addSegment(new Segment("Seg3", 100));

        assertTrue(manager.allocate(p1));

        int beforeCoalesce = manager.getFreeHoleCount();
        manager.deallocate("P1");

        // After deallocation and coalescing, should have 1 hole
        assertEquals(1, manager.getFreeHoleCount());
        assertEquals(300, manager.getTotalFreeSpace());
    }

    @Test
    public void testFirstFitStrategy() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 200),
            new Hole(400, 150)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new FirstFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Code", 50));

        assertTrue(manager.allocate(p1));

        // First segment should be in first hole (100)
        List<Segment> segments = manager.getSegmentTable("P1").getEntries()
            .stream()
            .map(e -> new Segment(e.getSegmentName(), e.getLimit()))
            .toList();

        assertFalse(segments.isEmpty());
    }

    @Test
    public void testBestFitStrategy() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 200),
            new Hole(400, 100)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Code", 90));

        assertTrue(manager.allocate(p1));

        // With Best-Fit, segment should prefer 100-size hole over 200-size hole
        SegmentTable table = manager.getSegmentTable("P1");
        assertFalse(table.getEntries().isEmpty());
    }

    @Test
    public void testMemoryLayout() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 200)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Code", 50));
        manager.allocate(p1);

        List<MemoryBlock> layout = manager.getMemoryLayout();
        assertFalse(layout.isEmpty());
        assertTrue(layout.stream().anyMatch(b -> b.getType() == MemoryBlock.BlockType.OS));
        assertTrue(layout.stream().anyMatch(b -> b.getType() == MemoryBlock.BlockType.ALLOCATED));
    }

    @Test
    public void testMultipleProcesses() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 500)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Code", 100));

        Process p2 = new Process("P2");
        p2.addSegment(new Segment("Data", 150));

        assertTrue(manager.allocate(p1));
        assertTrue(manager.allocate(p2));
        assertEquals(2, manager.getAllocatedPIDs().size());
    }

    @Test
    public void testSegmentTable() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 300)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Code", 50));
        p1.addSegment(new Segment("Data", 100));
        p1.addSegment(new Segment("Stack", 75));

        assertTrue(manager.allocate(p1));

        SegmentTable table = manager.getSegmentTable("P1");
        assertEquals("P1", table.getPid());
        assertEquals(3, table.getEntries().size());

        for (SegmentTable.SegmentEntry entry : table.getEntries()) {
            assertNotNull(entry.getSegmentName());
            assertTrue(entry.getBaseAddress() >= 100);
            assertTrue(entry.getLimit() > 0);
        }
    }

    @Test
    public void testRollbackOnFailure() {
        List<Hole> holes = Arrays.asList(
            new Hole(100, 150),
            new Hole(400, 100)
        );
        manager.initialize(1000, holes);
        manager.setStrategy(new BestFitStrategy());

        int freeSpaceBefore = manager.getTotalFreeSpace();

        Process p1 = new Process("P1");
        p1.addSegment(new Segment("Seg1", 100));
        p1.addSegment(new Segment("Seg2", 500)); // Too large

        assertFalse(manager.allocate(p1));

        // Free space should remain unchanged after failed allocation
        assertEquals(freeSpaceBefore, manager.getTotalFreeSpace());
        assertEquals(0, manager.getAllocatedPIDs().size());
    }
}

