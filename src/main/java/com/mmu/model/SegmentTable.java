package com.mmu.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a segment table for a process after allocation.
 * Maps segment names to their (baseAddress, limit) pairs.
 */
public class SegmentTable {
    private String pid;
    private List<SegmentEntry> entries;

    public SegmentTable(String pid) {
        this.pid = pid;
        this.entries = new ArrayList<>();
    }

    public String getPid() {
        return pid;
    }

    public void addEntry(String segmentName, int baseAddress, int limit) {
        entries.add(new SegmentEntry(segmentName, baseAddress, limit));
    }

    public List<SegmentEntry> getEntries() {
        return new ArrayList<>(entries);
    }

    /**
     * Inner class representing a single row in the segment table.
     */
    public static class SegmentEntry {
        private String segmentName;
        private int baseAddress;
        private int limit;

        public SegmentEntry(String segmentName, int baseAddress, int limit) {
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

