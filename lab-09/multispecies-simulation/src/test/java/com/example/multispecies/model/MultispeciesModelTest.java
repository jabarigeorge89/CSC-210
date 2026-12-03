package com.example.multispecies.model;

import java.util.List;

import org.junit.jupiter.api.Test;

import static com.example.multispecies.model.MultispeciesModel.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The three-species model, run without a window: one Euler step from the
 * defaults is hand-computable, no step can drive a population negative, a
 * species at zero stays at zero, and the default parameters keep all three
 * species alive and settle them to a steady state by t = 50.
 */
class MultispeciesModelTest {

    private static final double EXACT = 1e-12;

    // ── one Euler step ───────────────────────────────────────────────────

    @Test void firstStepFromTheDefaultsMatchesHandArithmetic() {
        // C = 0.9, R = 0.5, W = 0.2 with the default parameters:
        //   dC/dt = 1.5·0.9·(1 − 0.9) − 1.2·0.9·0.5           = 0.135 − 0.54        = −0.405
        //   dR/dt = 1.0·0.5·(1 − 0.5) + 0.6·0.9·0.5 − 0.7·0.5·0.2 = 0.25 + 0.27 − 0.07 =  0.45
        //   dW/dt = 0.5·0.2·(1 − 0.2) + 0.4·0.5·0.2           = 0.08 + 0.04         =  0.12
        // times DT = 0.01, added on
        double[] next = new MultispeciesModel().step(INITIAL_C, INITIAL_R, INITIAL_W, DT);
        assertEquals(0.89595, next[0], EXACT, "carrots");
        assertEquals(0.5045,  next[1], EXACT, "rabbits");
        assertEquals(0.2012,  next[2], EXACT, "wolves");
    }

    @Test void aStepNeverDrivesAPopulationNegative() {
        // almost no carrots, a plague of rabbits, a whole-unit step: both
        // derivatives are hugely negative and both land on the clamp
        double[] next = new MultispeciesModel().step(0.01, 5.0, 0.0, 1.0);
        assertArrayEquals(new double[] {0.0, 0.0, 0.0}, next, EXACT);
    }

    @Test void anExtinctSpeciesStaysExtinctButWolvesPersistWithoutRabbits() {
        // every term of dC/dt has C as a factor, every term of dR/dt has R;
        // the wolves' logistic self-growth 0.5·0.2·0.8 = 0.08 carries on alone
        double[] next = new MultispeciesModel().step(0.0, 0.0, 0.2, DT);
        assertEquals(0.0,    next[0], EXACT, "carrots");
        assertEquals(0.0,    next[1], EXACT, "rabbits");
        assertEquals(0.2008, next[2], EXACT, "wolves");
    }

    // ── whole runs ───────────────────────────────────────────────────────

    @Test void seriesStartAtTheFixedInitialPopulationsAndShareOneClock() {
        MultispeciesModel m = new MultispeciesModel();
        m.simulate();
        assertEquals(5001, m.carrots().size(), "t = 0, 0.01, …, 50");
        assertEquals(m.carrots().size(), m.rabbits().size());
        assertEquals(m.carrots().size(), m.wolves().size());
        assertEquals(INITIAL_C, m.carrots().get(0), EXACT);
        assertEquals(INITIAL_R, m.rabbits().get(0), EXACT);
        assertEquals(INITIAL_W, m.wolves().get(0),  EXACT);
    }

    @Test void defaultParametersKeepEveryPopulationPositive() {
        MultispeciesModel m = new MultispeciesModel();
        m.simulate();
        for (List<Double> series : List.of(m.carrots(), m.rabbits(), m.wolves())) {
            for (double v : series) assertTrue(v >= 0.0, "never negative");
            assertTrue(min(series) > 0.1, "nobody goes extinct");
        }
    }

    @Test void defaultParametersSettleToASteadyState() {
        MultispeciesModel m = new MultispeciesModel();
        m.simulate();
        List<Double> C = m.carrots(), R = m.rabbits(), W = m.wolves();
        // over the last five time units nothing moves by more than a trillionth
        assertTrue(tailSpread(C, 500) < 1e-9, "carrots flat");
        assertTrue(tailSpread(R, 500) < 1e-9, "rabbits flat");
        assertTrue(tailSpread(W, 500) < 1e-9, "wolves flat");
        // the resting point is 11/17, 7.5/17 and 23/17 — a fixed point of the step
        double c = last(C), r = last(R), w = last(W);
        assertEquals(0.6471, c, 1e-4);
        assertEquals(0.4412, r, 1e-4);
        assertEquals(1.3529, w, 1e-4);
        assertArrayEquals(new double[] {c, r, w}, m.step(c, r, w, DT), 1e-9, "stepping from it goes nowhere");
    }

    @Test void strongerPredationOnCarrotsLeavesFewerCarrotsAtEquilibrium() {
        MultispeciesModel m = new MultispeciesModel();
        m.simulate();
        double carrotsBefore = last(m.carrots());
        m.setA(3.0);                       // rabbits eat carrots 2.5× faster
        m.simulate();
        assertTrue(last(m.carrots()) < carrotsBefore, "fewer carrots when a grows");
        assertTrue(tailSpread(m.carrots(), 500) < 1e-6, "still settles");
    }

    @Test void aSetterChangesTheNextRunNotTheSeriesAlreadyComputed() {
        // this is why the window has a "Run Simulation" button
        MultispeciesModel m = new MultispeciesModel();
        m.simulate();
        double before = last(m.carrots());
        m.setA(3.0);
        assertEquals(before, last(m.carrots()), EXACT, "unchanged until simulate()");
        m.simulate();
        assertNotEquals(before, last(m.carrots()));
    }

    private static double last(List<Double> xs) { return xs.get(xs.size() - 1); }

    private static double min(List<Double> xs) {
        double m = Double.MAX_VALUE;
        for (double v : xs) m = Math.min(m, v);
        return m;
    }

    private static double tailSpread(List<Double> xs, int tail) {
        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
        for (int i = xs.size() - tail; i < xs.size(); i++) {
            lo = Math.min(lo, xs.get(i));
            hi = Math.max(hi, xs.get(i));
        }
        return hi - lo;
    }
}
