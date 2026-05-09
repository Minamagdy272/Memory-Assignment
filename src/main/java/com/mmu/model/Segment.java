package com.mmu.model;

/**
 * Represents a logical segment of a process (Code, Data, Stack, etc.).
 */
public class Segment {
    private String name;
    private int size;
    private int baseAddress;
    private int limit;

    public Segment(String name, int size) {
        this.name = name;
        this.size = size;
        this.baseAddress = -1;
        this.limit = -1;
    }

    public String getName() {
        return name;
    }

    public int getSize() {
        return size;
    }

    public int getBaseAddress() {
        return baseAddress;
    }

    public void setBaseAddress(int baseAddress) {
        this.baseAddress = baseAddress;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        this.limit = limit;
    }

    /**
     * Validates if an offset is within the segment's bounds.
     * @param offset logical offset to check
     * @return true if offset < limit, false otherwise
     */
    public boolean validateOffset(int offset) {
        return offset < limit;
    }

    @Override
    public String toString() {
        return String.format("%s (base=%d, limit=%d)", name, baseAddress, limit);
    }
}

