package com.mmu.model;

/**
 * Represents a free block of memory (a hole).
 */
public class Hole {
    private int start;
    private int size;

    public Hole(int start, int size) {
        this.start = start;
        this.size = size;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getEnd() {
        return start + size;
    }

    @Override
    public String toString() {
        return String.format("Hole(start=%d, size=%d, end=%d)", start, size, getEnd());
    }
}

