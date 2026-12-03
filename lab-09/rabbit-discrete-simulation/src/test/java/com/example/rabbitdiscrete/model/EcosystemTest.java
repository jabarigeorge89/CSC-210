package com.example.rabbitdiscrete.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whole generations without a window: the starting population, starvation,
 * the exact growth sequence when carrots are unlimited, determinism for a
 * seed, and the carrot supply capping a long run.
 */
class EcosystemTest {

    private static int[] populations(Ecosystem e, int generations) {
        int[] pops = new int[generations + 1];
        pops[0] = e.getPopulation();
        for (int g = 1; g <= generations; g++) {
            e.simulateGeneration();
            pops[g] = e.getPopulation();
        }
        return pops;
    }

    @Test
    void startsWithTheRequestedPopulation() {
        assertEquals(50, new Ecosystem(50, 100, new Random(1)).getPopulation());
        assertEquals(7, new Ecosystem(7, 0).getPopulation());
    }

    @Test
    void withNoCarrotsEveryoneStarvesInTwoGenerations() {
        Ecosystem e = new Ecosystem(50, 0, new Random(1));
        e.simulateGeneration();
        assertEquals(50, e.getPopulation(), "1.0 − 0.5 = 0.5: still alive");
        e.simulateGeneration();
        assertEquals(0, e.getPopulation(), "0.5 − 0.5 = 0.0: dead");
    }

    @Test
    void withUnlimitedCarrotsThePopulationGrowsEveryOtherGeneration() {
        // Every rabbit is identical, so the shuffles cannot change these numbers:
        // gen 1: all at 1.5 (no one willing); gen 2: all at 2.0 → 25 pairs → +25;
        // gen 3: all at 1.5; gen 4: all at 2.0 → 37 pairs (one rabbit left over) → +37.
        int[] pops = populations(new Ecosystem(50, 1_000_000, new Random(3)), 4);
        assertEquals(50, pops[1]);
        assertEquals(75, pops[2]);
        assertEquals(75, pops[3]);
        assertEquals(112, pops[4]);
    }

    @Test
    void sameSeedReplaysTheSameRun() {
        int[] a = populations(new Ecosystem(50, 100, new Random(42)), 300);
        int[] b = populations(new Ecosystem(50, 100, new Random(42)), 300);
        for (int g = 0; g <= 300; g++) assertEquals(a[g], b[g], "generation " + g);
    }

    @Test
    void differentSeedsGiveDifferentRuns() {
        int[] a = populations(new Ecosystem(50, 100, new Random(1)), 300);
        int[] b = populations(new Ecosystem(50, 100, new Random(2)), 300);
        boolean differs = false;
        for (int g = 0; g <= 300 && !differs; g++) differs = a[g] != b[g];
        assertTrue(differs, "two seeds should not produce the same population sequence");
    }

    @Test
    void theCarrotSupplyCapsALongRunWithoutKillingIt() {
        // 100 carrots a generation feed about 200 rabbits (each burns 0.5), so the
        // population should settle somewhat below that (mating costs energy too) and
        // never die out.  Seed 42 lands in 167..187 from generation 50 on.
        int[] pops = populations(new Ecosystem(50, 100, new Random(42)), 300);
        int lo = Integer.MAX_VALUE, hi = 0;
        for (int g = 50; g <= 300; g++) { lo = Math.min(lo, pops[g]); hi = Math.max(hi, pops[g]); }
        assertTrue(lo >= 100, "the population never dies out or crashes: min " + lo);
        assertTrue(hi <= 300, "and never outruns the carrots: max " + hi);
    }
}
