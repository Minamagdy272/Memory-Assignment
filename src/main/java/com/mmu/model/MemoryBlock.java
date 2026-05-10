package com.mmu.model;

/**
 * Data Transfer Object representing a memory block for visualization.
 * Used by MemoryMapCanvas to render the memory layout.
 */
public class MemoryBlock {
    public enum BlockType {
        OS, ALLOCATED, HOLE, UNAVAILABLE
    }

    private int start;
    private int end;
    private String label;
    private BlockType type;
    private String pid;

    public MemoryBlock(int start, int end, String label, BlockType type, String pid) {
        this.start = start;
        this.end = end;
        this.label = label;
        this.type = type;
        this.pid = pid;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public int getSize() {
        return end - start;
    }

    public String getLabel() {
        return label;
    }

    public BlockType getType() {
        return type;
    }

    public String getPid() {
        return pid;
    }

    @Override
    public String toString() {
        return String.format("MemoryBlock{%s [%d-%d] %s, pid=%s}", type, start, end, label, pid);
    }
}

