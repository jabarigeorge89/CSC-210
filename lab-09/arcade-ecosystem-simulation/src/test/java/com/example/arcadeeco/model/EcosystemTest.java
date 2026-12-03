package com.example.arcadeeco.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The three-species rules stepped without a window: starting counts,
 * determinism for a seed, the two lifespans, carrot refills, wolves eating
 * rabbits, both carrying-capacity brakes, and the walls.
 */
class EcosystemTest {

    private static final int W = 800, H = 600;

    private static Ecosystem world(int rabbits, int wolves, int carrotMax, int interval, long seed) {
        return new Ecosystem(W, H, rabbits, wolves, carrotMax, interval, new Random(seed));
    }

    /** Steps the world through ticks 1..n, as the GUI timer would. */
    private static void run(Ecosystem e, int ticks) {
        for (int t = 1; t <= ticks; t++) e.update(t);
    }

    @Test
    void startsWithTheRequestedAnimalsAndCarrots() {
        Ecosystem e = world(5, 3, 20, 500, 1);
        assertEquals(5, e.getRabbitCount());
        assertEquals(3, e.getWolfCount());
        assertEquals(20, e.getCarrotCount());
        assertEquals(W, e.getWidth());
        assertEquals(H, e.getHeight());
    }

    @Test
    void sameSeedReplaysTheSameRun() {
        Ecosystem a = world(5, 3, 20, 100, 42);
        Ecosystem b = world(5, 3, 20, 100, 42);
        for (int t = 1; t <= 700; t++) {
            a.update(t);
            b.update(t);
            assertEquals(a.getRabbitCount(), b.getRabbitCount(), "rabbits at tick " + t);
            assertEquals(a.getWolfCount(), b.getWolfCount(), "wolves at tick " + t);
            assertEquals(a.getCarrotCount(), b.getCarrotCount(), "carrots at tick " + t);
        }
        for (int i = 0; i < a.getWolfCount(); i++) {
            assertEquals(a.getWolves().get(i).getX(), b.getWolves().get(i).getX(), 0.0);
            assertEquals(a.getWolves().get(i).getY(), b.getWolves().get(i).getY(), 0.0);
        }
    }

    @Test
    void differentSeedsGiveDifferentRuns() {
        Ecosystem a = world(5, 3, 20, 100, 1);
        Ecosystem b = world(5, 3, 20, 100, 2);
        run(a, 300);
        run(b, 300);
        boolean differs = a.getRabbitCount() != b.getRabbitCount()
                || a.getWolfCount() != b.getWolfCount()
                || a.getWolves().get(0).getX() != b.getWolves().get(0).getX();
        assertTrue(differs, "two seeds should not produce the same world");
    }

    @Test
    void rabbitsDieTheTickAfterFiveHundred() {
        Ecosystem e = world(5, 0, 0, 500, 9);        // no wolves, no carrots: nothing eats or breeds
        run(e, 500);
        assertEquals(5, e.getRabbitCount(), "alive through tick 500");
        e.update(501);
        assertEquals(0, e.getRabbitCount(), "all gone at tick 501");
    }

    @Test
    void wolvesDieTheTickAfterSixHundred() {
        Ecosystem e = world(0, 4, 0, 500, 9);        // no rabbits: nothing to eat
        run(e, 600);
        assertEquals(4, e.getWolfCount(), "alive through tick 600");
        e.update(601);
        assertEquals(0, e.getWolfCount(), "all gone at tick 601");
    }

    @Test
    void carrotsAreRefilledOnTheIntervalAndNeverExceedTheMaximum() {
        Ecosystem e = world(50, 0, 20, 100, 11);
        int previous = e.getCarrotCount();
        for (int t = 1; t < 100; t++) {
            e.update(t);
            assertTrue(e.getCarrotCount() <= previous, "between refills carrots only disappear");
            previous = e.getCarrotCount();
        }
        assertTrue(e.getCarrotCount() < 20, "fifty rabbits eat something in 99 ticks");
        List<Carrot> before = new ArrayList<>(e.getCarrots());
        e.update(100);
        assertTrue(Collections.disjoint(before, e.getCarrots()), "the refill replaces every carrot");
        assertTrue(e.getCarrotCount() <= 20, "never more than the maximum");
    }

    @Test
    void wolvesEatRabbitsButAtTheirCapacityHaveNoOffspring() {
        Ecosystem e = world(100, 20, 0, 1000, 5);    // 20 wolves == wolfCarryingCapacity; no carrots
        for (int t = 1; t <= 300; t++) {
            e.update(t);
            assertEquals(20, e.getWolfCount(), "tick " + t + ": the wolves' logistic factor is zero");
        }
        assertTrue(e.getRabbitCount() < 100, "wolves ate some rabbits: " + e.getRabbitCount());
    }

    @Test
    void aFewWolvesAmongManyRabbitsBreed() {
        Ecosystem e = world(200, 3, 0, 1000, 17);
        run(e, 300);
        assertTrue(e.getWolfCount() > 3, "wolves that eat below capacity breed: " + e.getWolfCount());
        assertTrue(e.getWolfCount() <= 3 + 2 * 3 * 300, "never more than two offspring per meal");
    }

    @Test
    void rabbitsAboveTheirCapacityHaveNoOffspring() {
        Ecosystem e = world(60, 0, 200, 1, 5);       // 60 > rabbitCarryingCapacity (50), carrots every tick
        for (int t = 1; t <= 200; t++) {
            e.update(t);
            assertEquals(60, e.getRabbitCount(), "tick " + t + ": the rabbits' logistic factor is negative");
        }
    }

    @Test
    void theConstantsAreTheLabsNumbers() {
        Ecosystem e = world(1, 1, 1, 1, 1);
        assertEquals(50, e.rabbitCarryingCapacity);
        assertEquals(20, e.wolfCarryingCapacity);
        assertEquals(3, e.rabbitFecundity);
        assertEquals(2, e.wolfFecundity);
        // 5 of 50 rabbits: 3 × 0.9 = 2.7 → 2 offspring; 3 of 20 wolves: 2 × 0.85 = 1.7 → 1.
        assertEquals(2, (int) (e.rabbitFecundity * (1 - 5.0 / e.rabbitCarryingCapacity)));
        assertEquals(1, (int) (e.wolfFecundity * (1 - 3.0 / e.wolfCarryingCapacity)));
    }

    @Test
    void nobodyLeavesTheField() {
        Ecosystem e = world(30, 10, 20, 500, 13);
        run(e, 400);
        assertTrue(e.getWolfCount() > 0);
        for (Rabbit r : e.getRabbits()) {
            assertTrue(r.getX() >= 0 && r.getX() <= W - r.getSize(), "rabbit x " + r.getX());
            assertTrue(r.getY() >= 0 && r.getY() <= H - r.getSize(), "rabbit y " + r.getY());
        }
        for (Wolf w : e.getWolves()) {
            assertTrue(w.getX() >= 0 && w.getX() <= W - w.getSize(), "wolf x " + w.getX());
            assertTrue(w.getY() >= 0 && w.getY() <= H - w.getSize(), "wolf y " + w.getY());
        }
        for (Carrot c : e.getCarrots()) {
            assertTrue(c.getX() >= 0 && c.getX() < W - 10, "carrot x " + c.getX());
            assertTrue(c.getY() >= 0 && c.getY() < H - 10, "carrot y " + c.getY());
        }
    }
}
