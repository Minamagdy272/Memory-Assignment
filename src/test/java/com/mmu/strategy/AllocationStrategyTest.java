package com.mmu.strategy;

import com.mmu.model.Hole;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

/**
 * Unit tests for allocation strategies.
 */
public class AllocationStrategyTest {

    @Test
    public void testFirstFitBasic() {
        AllocationStrategy strategy = new FirstFitStrategy();
        List<Hole> holes = Arrays.asList(
            new Hole(100, 50),
            new Hole(200, 100),
            new Hole(350, 75)
        );

        Hole result = strategy.findHole(holes, 80);
        assertNotNull(result);
        assertEquals(200, result.getStart());
    }

    @Test
    public void testFirstFitExactMatch() {
        AllocationStrategy strategy = new FirstFitStrategy();
        List<Hole> holes = Arrays.asList(
            new Hole(100, 100),
            new Hole(250, 100)
        );

        Hole result = strategy.findHole(holes, 100);
        assertNotNull(result);
        assertEquals(100, result.getStart());
    }

    @Test
    public void testFirstFitNoFit() {
        AllocationStrategy strategy = new FirstFitStrategy();
        List<Hole> holes = Arrays.asList(
            new Hole(100, 50),
            new Hole(200, 75)
        );

        Hole result = strategy.findHole(holes, 100);
        assertNull(result);
    }

    @Test
    public void testFirstFitEmptyList() {
        AllocationStrategy strategy = new FirstFitStrategy();
        Hole result = strategy.findHole(new ArrayList<>(), 100);
        assertNull(result);
    }

    @Test
    public void testBestFitBasic() {
        AllocationStrategy strategy = new BestFitStrategy();
        List<Hole> holes = Arrays.asList(
            new Hole(100, 200),
            new Hole(350, 100),
            new Hole(500, 150)
        );

        Hole result = strategy.findHole(holes, 80);
        assertNotNull(result);
        assertEquals(350, result.getStart()); // Smallest hole that fits
    }

    @Test
    public void testBestFitExactMatch() {
        AllocationStrategy strategy = new BestFitStrategy();
        List<Hole> holes = Arrays.asList(
            new Hole(100, 200),
            new Hole(350, 100),
            new Hole(500, 100)
        );

        Hole result = strategy.findHole(holes, 100);
        assertNotNull(result);
        // Should return one of the 100-size holes
        assertTrue(result.getSize() == 100);
    }

    @Test
    public void testBestFitNoFit() {
        AllocationStrategy strategy = new BestFitStrategy();
        List<Hole> holes = Arrays.asList(
            new Hole(100, 50),
            new Hole(200, 75)
        );

        Hole result = strategy.findHole(holes, 100);
        assertNull(result);
    }

    @Test
    public void testBestFitMinimizeWaste() {
        AllocationStrategy strategy = new BestFitStrategy();
        List<Hole> holes = Arrays.asList(
            new Hole(100, 1000),
            new Hole(1200, 500),
            new Hole(1800, 120)
        );

        Hole result = strategy.findHole(holes, 80);
        assertNotNull(result);
        assertEquals(1800, result.getStart()); // Chooses smallest fit (120 > 80)
    }

    @Test
    public void testStrategyNames() {
        AllocationStrategy firstFit = new FirstFitStrategy();
        AllocationStrategy bestFit = new BestFitStrategy();

        assertEquals("First-Fit", firstFit.getStrategyName());
        assertEquals("Best-Fit", bestFit.getStrategyName());
    }

    @Test
    public void testComparisonFirstVsBestFit() {
        AllocationStrategy firstFit = new FirstFitStrategy();
        AllocationStrategy bestFit = new BestFitStrategy();

        List<Hole> holes = Arrays.asList(
            new Hole(100, 500),
            new Hole(650, 200),
            new Hole(900, 150)
        );

        Hole firstFitResult = firstFit.findHole(holes, 100);
        Hole bestFitResult = bestFit.findHole(holes, 100);

        // First-Fit should pick first hole (100-start, 500-size)
        assertEquals(100, firstFitResult.getStart());

        // Best-Fit should pick smallest hole (900-start, 150-size)
        assertEquals(900, bestFitResult.getStart());
    }

    @Test
    public void testLargeHoleList() {
        AllocationStrategy strategy = new BestFitStrategy();
        List<Hole> holes = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            holes.add(new Hole(i * 100, (i % 10 + 1) * 50));
        }

        Hole result = strategy.findHole(holes, 75);
        assertNotNull(result);
        assertTrue(result.getSize() >= 75);
    }
}

