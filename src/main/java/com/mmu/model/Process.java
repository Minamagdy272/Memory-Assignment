package com.mmu.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a process with one or more segments.
 */
public class Process {
    private String pid;
    private List<Segment> segments;

    public Process(String pid) {
        this.pid = pid;
        this.segments = new ArrayList<>();
    }

    public String getPid() {
        return pid;
    }

    public void addSegment(Segment segment) {
        segments.add(segment);
    }

    public List<Segment> getSegments() {
        return new ArrayList<>(segments);
    }

    public int getSegmentCount() {
        return segments.size();
    }

    public int getTotalSize() {
        return segments.stream().mapToInt(Segment::getSize).sum();
    }

    @Override
    public String toString() {
        return "Process{" + "pid='" + pid + '\'' + ", segments=" + segments + '}';
    }
}

