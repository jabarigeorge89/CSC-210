package com.example.interactivelogistic.model;

import java.util.List;

import org.junit.jupiter.api.Test;

import static com.example.interactivelogistic.model.LogisticModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The continuous logistic model, stepped without a window: one Euler step
 * is hand-computable, the default curve climbs monotonically to K, a start
 * above K falls back to K, r = 0 is flat, doubling r halves the time to
 * 90 % of K, and a population can never go negative.
 */
class LogisticModelTest {

    private static final double EXACT = 1e-12;

    // ── one Euler step ───────────────────────────────────────────────────

    @Test void oneEulerStepFromTheDefaultsIsHandComputable() {
        // x = 0.1, r = 1, K = 1: dx/dt = 1 · 0.1 · (1 − 0.1) = 0.09;
        // a step of 0.05 adds 0.09 · 0.05 = 0.0045
        assertEquals(0.1045, eulerStep(0.1, 1.0, 1.0, 0.05), EXACT);
    }

    @Test void aPopulationExactlyAtKDoesNotMove() {
        // the (1 − x/K) factor is zero, so the rate is zero
        assertEquals(1.0, eulerStep(1.0, 1.0, 1.0, 0.05), EXACT);
    }

    @Test void aStepNeverGoesBelowZero() {
        // x = 5 with K = 1 gives dx/dt = 5 · (1 − 5) = −20; a whole-unit step
        // would land at −15, and the clamp holds it at zero instead
        assertEquals(0.0, eulerStep(5.0, 1.0, 1.0, 1.0), EXACT);
    }

    // ── whole curves ─────────────────────────────────────────────────────

    @Test void defaultCurveClimbsMonotonicallyToK() {
        LogisticModel m = new LogisticModel();
        m.simulate();
        List<Double> x = m.population();
        assertEquals(DEFAULT_X0, x.get(0), EXACT, "starts at x0");
        for (int i = 1; i < x.size(); i++) {
            assertTrue(x.get(i) >= x.get(i - 1), "never falls, at step " + i);
            assertTrue(x.get(i) <= DEFAULT_K, "never overshoots K, at step " + i);
        }
        assertEquals(DEFAULT_K, x.get(x.size() - 1), 1e-6, "within a millionth of K by t = 20");
    }

    @Test void startingAboveKFallsBackToK() {
        LogisticModel m = new LogisticModel();
        m.setX0(1.5);                      // the setter re-runs the simulation
        List<Double> x = m.population();
        assertEquals(1.5,    x.get(0), EXACT);
        assertEquals(1.4625, x.get(1), EXACT, "1.5 + 1 · 1.5 · (1 − 1.5) · 0.05");
        for (int i = 1; i < x.size(); i++) {
            assertTrue(x.get(i) <= x.get(i - 1), "never rises, at step " + i);
            assertTrue(x.get(i) >= DEFAULT_K, "never undershoots K, at step " + i);
        }
        assertEquals(DEFAULT_K, x.get(x.size() - 1), 1e-6);
    }

    @Test void zeroGrowthRateLeavesThePopulationFlat() {
        LogisticModel m = new LogisticModel();
        m.setR(0.0);
        for (double x : m.population()) assertEquals(DEFAULT_X0, x, EXACT);
    }

    @Test void doublingRHalvesTheTimeToReachNinetyPercentOfK() {
        LogisticModel m = new LogisticModel();
        m.setR(1.0);
        int slow = firstIndexAtLeast(m.population(), 0.9);
        m.setR(2.0);
        int fast = firstIndexAtLeast(m.population(), 0.9);
        assertEquals(88, slow, "r = 1 reaches 0.9 at t = 4.4");
        assertEquals(44, fast, "r = 2 reaches 0.9 at t = 2.2");
    }

    @Test void timeAxisRunsFromZeroInStepsOfDtAndMatchesThePopulation() {
        LogisticModel m = new LogisticModel();
        m.simulate();
        List<Double> t = m.time();
        assertEquals(m.population().size(), t.size(), "one time per population sample");
        assertEquals(400, t.size(), "t = 0, 0.05, …, 19.95");
        assertEquals(0.0, t.get(0), EXACT);
        for (int i = 0; i < t.size(); i++) assertEquals(i * DT, t.get(i), 1e-9, "sample " + i);
        double last = t.get(t.size() - 1);
        assertTrue(last <= T_MAX && last + DT > T_MAX, "stops just short of T_MAX");
    }

    private static int firstIndexAtLeast(List<Double> xs, double level) {
        for (int i = 0; i < xs.size(); i++) if (xs.get(i) >= level) return i;
        return -1;
    }
}
