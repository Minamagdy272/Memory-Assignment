package com.mmu.strategy;

import com.mmu.model.Hole;
import java.util.List;

/**
 * First-Fit allocation strategy.
 * Selects the first hole that can fit the segment.
 */
public class FirstFitStrategy implements AllocationStrategy {

    @Override
    public Hole findHole(List<Hole> holes, int segmentSize) {
        for (Hole hole : holes) {
            if (hole.getSize() >= segmentSize) {
                return hole;
            }
        }
        return null;
    }

    @Override
    public String getStrategyName() {
        return "First-Fit";
    }

    @Override
    public String toString() {
        return getStrategyName();
    }
}

