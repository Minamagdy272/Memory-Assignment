package com.mmu.strategy;

import com.mmu.model.Hole;
import java.util.List;

/**
 * Strategy interface for memory allocation algorithms.
 */
public interface AllocationStrategy {
    /**
     * Finds a suitable hole for the given segment size.
     * @param holes list of available holes
     * @param segmentSize size of the segment to allocate
     * @return suitable hole, or null if none found
     */
    Hole findHole(List<Hole> holes, int segmentSize);

    /**
     * Returns the name of this strategy.
     * @return strategy name
     */
    String getStrategyName();
}

