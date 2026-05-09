package com.mmu.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for model classes.
 */
public class ModelTest {

    @Test
    public void testSegmentCreation() {
        Segment segment = new Segment("Code", 100);
        assertEquals("Code", segment.getName());
        assertEquals(100, segment.getSize());
        assertEquals(-1, segment.getBaseAddress());
        assertEquals(-1, segment.getLimit());
    }

    @Test
    public void testSegmentAddressAssignment() {
        Segment segment = new Segment("Data", 200);
        segment.setBaseAddress(500);
        segment.setLimit(200);

        assertEquals(500, segment.getBaseAddress());
        assertEquals(200, segment.getLimit());
    }

    @Test
    public void testSegmentOffsetValidation() {
        Segment segment = new Segment("Stack", 100);
        segment.setLimit(100);

        assertTrue(segment.validateOffset(0));
        assertTrue(segment.validateOffset(99));
        assertFalse(segment.validateOffset(100));
        assertFalse(segment.validateOffset(125));
    }

    @Test
    public void testHoleCreation() {
        Hole hole = new Hole(100, 200);
        assertEquals(100, hole.getStart());
        assertEquals(200, hole.getSize());
        assertEquals(300, hole.getEnd());
    }

    @Test
    public void testHoleModification() {
        Hole hole = new Hole(100, 200);
        hole.setStart(150);
        hole.setSize(150);

        assertEquals(150, hole.getStart());
        assertEquals(150, hole.getSize());
        assertEquals(300, hole.getEnd());
    }

    @Test
    public void testProcessCreation() {
        Process process = new Process("P1");
        assertEquals("P1", process.getPid());
        assertEquals(0, process.getSegmentCount());
    }

    @Test
    public void testProcessAddSegments() {
        Process process = new Process("P1");
        process.addSegment(new Segment("Code", 50));
        process.addSegment(new Segment("Data", 100));
        process.addSegment(new Segment("Stack", 75));

        assertEquals(3, process.getSegmentCount());
        assertEquals(225, process.getTotalSize());
    }

    @Test
    public void testProcessGetSegments() {
        Process process = new Process("P1");
        Segment code = new Segment("Code", 50);
        process.addSegment(code);

        java.util.List<Segment> segments = process.getSegments();
        assertEquals(1, segments.size());
        assertEquals("Code", segments.get(0).getName());
    }

    @Test
    public void testSegmentTableCreation() {
        SegmentTable table = new SegmentTable("P1");
        assertEquals("P1", table.getPid());
        assertEquals(0, table.getEntries().size());
    }

    @Test
    public void testSegmentTableAddEntries() {
        SegmentTable table = new SegmentTable("P1");
        table.addEntry("Code", 100, 50);
        table.addEntry("Data", 200, 100);

        assertEquals(2, table.getEntries().size());

        SegmentTable.SegmentEntry firstEntry = table.getEntries().get(0);
        assertEquals("Code", firstEntry.getSegmentName());
        assertEquals(100, firstEntry.getBaseAddress());
        assertEquals(50, firstEntry.getLimit());
    }

    @Test
    public void testMemoryBlockCreation() {
        MemoryBlock block = new MemoryBlock(100, 200, "P1 : Code", MemoryBlock.BlockType.ALLOCATED, "P1");

        assertEquals(100, block.getStart());
        assertEquals(200, block.getEnd());
        assertEquals(100, block.getSize());
        assertEquals("P1 : Code", block.getLabel());
        assertEquals(MemoryBlock.BlockType.ALLOCATED, block.getType());
        assertEquals("P1", block.getPid());
    }

    @Test
    public void testMemoryBlockTypes() {
        MemoryBlock osBlock = new MemoryBlock(0, 100, "OS", MemoryBlock.BlockType.OS, null);
        MemoryBlock allocBlock = new MemoryBlock(100, 200, "P1 : Data", MemoryBlock.BlockType.ALLOCATED, "P1");
        MemoryBlock holeBlock = new MemoryBlock(200, 300, "HOLE", MemoryBlock.BlockType.HOLE, null);

        assertEquals(MemoryBlock.BlockType.OS, osBlock.getType());
        assertEquals(MemoryBlock.BlockType.ALLOCATED, allocBlock.getType());
        assertEquals(MemoryBlock.BlockType.HOLE, holeBlock.getType());
    }

    @Test
    public void testMemoryBlockSize() {
        MemoryBlock block = new MemoryBlock(1000, 1500, "Test", MemoryBlock.BlockType.ALLOCATED, "P1");
        assertEquals(500, block.getSize());
    }

    @Test
    public void testSegmentTableEntryImmutability() {
        SegmentTable.SegmentEntry entry = new SegmentTable.SegmentEntry("Code", 100, 50);

        assertEquals("Code", entry.getSegmentName());
        assertEquals(100, entry.getBaseAddress());
        assertEquals(50, entry.getLimit());
    }
}

