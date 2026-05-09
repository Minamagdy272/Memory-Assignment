package com.mmu.strategy;

import com.mmu.model.Hole;
import java.util.List;

/**
 * Best-Fit allocation strategy.
 * Selects the smallest hole that can fit the segment (minimizes wasted space).
 */
public class BestFitStrategy implements AllocationStrategy {

    @Override
    public Hole findHole(List<Hole> holes, int segmentSize) {
        Hole bestHole = null;
        int bestSize = Integer.MAX_VALUE;

        for (Hole hole : holes) {
            if (hole.getSize() >= segmentSize && hole.getSize() < bestSize) {
                bestHole = hole;
                bestSize = hole.getSize();
            }
        }

        return bestHole;
    }

    @Override
    public String getStrategyName() {
        return "Best-Fit";
    }

    @Override
    public String toString() {
        return getStrategyName();
    }
}

