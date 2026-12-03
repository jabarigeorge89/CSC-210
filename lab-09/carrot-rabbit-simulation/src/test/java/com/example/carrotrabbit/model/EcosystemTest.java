package com.example.carrotrabbit.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The world rules stepped without a window: starting counts, determinism for
 * a seed, the 500-tick lifespan, carrot refills on the interval, the
 * carrying-capacity brake, and the walls.
 */
class EcosystemTest {

    private static final int W = 800, H = 600;

    private static Ecosystem world(int rabbits, int carrotMax, int interval, long seed) {
        return new Ecosystem(W, H, rabbits, carrotMax, interval, new Random(seed));
    }

    /** Steps the world through ticks 1..n, as the GUI timer would. */
    private static void run(Ecosystem e, int ticks) {
        for (int t = 1; t <= ticks; t++) e.update(t);
    }

    @Test
    void startsWithTheRequestedRabbitsAndCarrots() {
        Ecosystem e = world(5, 20, 500, 1);
        assertEquals(5, e.getRabbitCount());
        assertEquals(20, e.getCarrotCount());
        assertEquals(W, e.getWidth());
        assertEquals(H, e.getHeight());
    }

    @Test
    void everythingStartsInsideTheField() {
        Ecosystem e = world(40, 60, 500, 3);
        for (Carrot c : e.getCarrots()) {
            assertTrue(c.getX() >= 0 && c.getX() < W - 10, "carrot x " + c.getX());
            assertTrue(c.getY() >= 0 && c.getY() < H - 10, "carrot y " + c.getY());
        }
        for (Rabbit r : e.getRabbits()) {
            assertTrue(r.getX() >= 0 && r.getX() < W, "rabbit x " + r.getX());
            assertTrue(r.getY() >= 0 && r.getY() < H, "rabbit y " + r.getY());
        }
    }

    @Test
    void sameSeedReplaysTheSameRun() {
        Ecosystem a = world(5, 20, 100, 42);
        Ecosystem b = world(5, 20, 100, 42);
        for (int t = 1; t <= 600; t++) {
            a.update(t);
            b.update(t);
            assertEquals(a.getRabbitCount(), b.getRabbitCount(), "rabbits at tick " + t);
            assertEquals(a.getCarrotCount(), b.getCarrotCount(), "carrots at tick " + t);
        }
        for (int i = 0; i < a.getRabbitCount(); i++) {
            assertEquals(a.getRabbits().get(i).getX(), b.getRabbits().get(i).getX(), 0.0);
            assertEquals(a.getRabbits().get(i).getY(), b.getRabbits().get(i).getY(), 0.0);
        }
    }

    @Test
    void differentSeedsGiveDifferentRuns() {
        Ecosystem a = world(5, 20, 100, 1);
        Ecosystem b = world(5, 20, 100, 2);
        run(a, 300);
        run(b, 300);
        boolean differs = a.getRabbitCount() != b.getRabbitCount()
                || a.getRabbits().get(0).getX() != b.getRabbits().get(0).getX();
        assertTrue(differs, "two seeds should not produce the same world");
    }

    @Test
    void rabbitsDieTheTickAfterTheirLifespan() {
        Ecosystem e = world(5, 0, 500, 9);          // no carrots: nothing can breed
        run(e, 500);
        assertEquals(5, e.getRabbitCount(), "alive through tick 500");
        e.update(501);
        assertEquals(0, e.getRabbitCount(), "all gone at tick 501");
    }

    @Test
    void carrotsAreRefilledOnTheIntervalAndNeverExceedTheMaximum() {
        Ecosystem e = world(50, 20, 100, 11);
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
        assertTrue(e.getCarrotCount() <= 20 && e.getCarrotCount() >= 20 - 50,
                "a fresh crop of 20, less whatever was eaten this tick");
    }

    @Test
    void aPopulationAboveTheCarryingCapacityHasNoOffspring() {
        Ecosystem e = world(60, 200, 1, 5);         // 60 > rabbitCarryingCapacity (50), carrots every tick
        for (int t = 1; t <= 200; t++) {
            e.update(t);
            assertEquals(60, e.getRabbitCount(), "tick " + t + ": the logistic factor is negative");
        }
    }

    @Test
    void aSmallPopulationWithPlentyOfCarrotsGrows() {
        Ecosystem e = world(5, 200, 1, 7);
        run(e, 200);
        assertTrue(e.getRabbitCount() > 5, "rabbits that eat below capacity breed: " + e.getRabbitCount());
        assertTrue(e.getRabbitCount() <= 5 + 3 * 200 * 5, "never more than three offspring per meal");
    }

    @Test
    void theLogisticFactorTruncatesOffspringToWholeRabbits() {
        Ecosystem e = world(5, 200, 1, 7);
        // With 5 of 50: 3 × (1 − 0.1) = 2.7 → 2 offspring per meal, never 3.
        assertEquals(50, e.rabbitCarryingCapacity);
        assertEquals(3, e.rabbitFecundity);
        assertEquals(2, (int) (e.rabbitFecundity * (1 - 5.0 / e.rabbitCarryingCapacity)));
    }

    @Test
    void rabbitsNeverLeaveTheField() {
        Ecosystem e = world(30, 20, 500, 13);
        run(e, 400);
        assertFalse(e.getRabbits().isEmpty());
        for (Rabbit r : e.getRabbits()) {
            assertTrue(r.getX() >= 0 && r.getX() <= W - r.getSize(), "x " + r.getX());
            assertTrue(r.getY() >= 0 && r.getY() <= H - r.getSize(), "y " + r.getY());
        }
    }
}
