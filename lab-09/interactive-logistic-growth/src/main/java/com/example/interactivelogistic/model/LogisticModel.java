package com.example.interactivelogistic.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Continuous logistic growth, dx/dt = r·x·(1 − x/K), integrated with Euler's
 * method.
 *
 * <p>The discrete logistic map of Lab 08 jumps from one generation to the
 * next.  This model instead treats time as continuous: at every instant the
 * population grows at a <em>rate</em> r·x·(1 − x/K) — exponential growth
 * (r·x) throttled by how close x already is to the carrying capacity K.  A
 * computer cannot follow a continuous curve exactly, so {@link #simulate()}
 * takes small steps of {@link #DT}: it adds rate × DT to x, records the
 * point, and repeats until {@link #T_MAX}.  That is Euler's method, and
 * {@link #eulerStep} is one such step.
 *
 * <p>The three parameters are the ones the window's sliders control.  Each
 * setter re-runs the simulation, so {@link #time()} and {@link #population()}
 * always describe the current parameters once {@link #simulate()} has run.
 * There is no Swing here: the unit tests step the model without a window.
 */
public final class LogisticModel {

    /** Growth rate r the program starts with (the r slider's initial value). */
    public static final double DEFAULT_R = 1.0;
    /** Carrying capacity K the program starts with. */
    public static final double DEFAULT_K = 1.0;
    /** Starting population x₀ the program starts with. */
    public static final double DEFAULT_X0 = 0.1;
    /** Euler time step: how far t advances between recorded samples. */
    public static final double DT = 0.05;
    /** The simulation runs from t = 0 to this time. */
    public static final double T_MAX = 20.0;

    private double r  = DEFAULT_R;
    private double K  = DEFAULT_K;   // capital K, as in the equation
    private double x0 = DEFAULT_X0;
    private final ArrayList<Double> time       = new ArrayList<>();
    private final ArrayList<Double> population = new ArrayList<>();

    /**
     * Creates a model with the default r, K and x₀.  No samples exist until
     * the first {@link #simulate()}; the panel calls it in its constructor.
     */
    public LogisticModel() {}

    /**
     * One Euler step of the logistic equation: the growth rate at the current
     * population, r·x·(1 − x/K), times the step length, added to x.  The
     * result is clamped at zero because a population cannot be negative,
     * however far a large step overshoots.
     *
     * @param x  the population now
     * @param r  the intrinsic growth rate
     * @param k  the carrying capacity; must be positive (the window's K slider
     *           never lets it reach zero)
     * @param dt the step length in time
     * @return the population {@code dt} later
     */
    public static double eulerStep(double x, double r, double k, double dt) {
        double dx = r * x * (1 - x / k);
        return Math.max(0, x + dx * dt);
    }

    /**
     * Recomputes the whole curve: starting from x₀ at t = 0, repeatedly
     * applies {@link #eulerStep} with {@link #DT} until t passes
     * {@link #T_MAX}, recording every (t, x) sample along the way.
     */
    public void simulate() {
        time.clear();
        population.clear();
        double t = 0, x = x0;
        while (t <= T_MAX) {
            time.add(t);
            population.add(x);
            x = eulerStep(x, r, K, DT);
            t += DT;
        }
    }

    /**
     * Changes the growth rate and recomputes the curve.  A larger r climbs
     * toward K sooner; r = 0 leaves the population flat at x₀.
     *
     * @param r the new intrinsic growth rate
     */
    public void setR(double r) { this.r = r; simulate(); }

    /**
     * Changes the carrying capacity and recomputes the curve.  The population
     * tends to K from either side: upward if x₀ &lt; K, downward if x₀ &gt; K.
     *
     * @param k the new carrying capacity, greater than zero
     */
    public void setK(double k) { this.K = k; simulate(); }

    /**
     * Changes the starting population and recomputes the curve.
     *
     * @param x0 the population at t = 0
     */
    public void setX0(double x0) { this.x0 = x0; simulate(); }

    /**
     * The growth rate the curve was last computed with.
     *
     * @return the current r
     */
    public double r() { return r; }

    /**
     * The carrying capacity the curve was last computed with.
     *
     * @return the current K
     */
    public double k() { return K; }

    /**
     * The starting population the curve was last computed with.
     *
     * @return the current x₀
     */
    public double x0() { return x0; }

    /**
     * The sample times of the last {@link #simulate()}: 0, DT, 2·DT, … up to
     * {@link #T_MAX}, one entry per entry of {@link #population()}.
     *
     * @return a read-only view of the times
     */
    public List<Double> time() { return Collections.unmodifiableList(time); }

    /**
     * The population at each entry of {@link #time()}, from the last
     * {@link #simulate()}.
     *
     * @return a read-only view of the populations
     */
    public List<Double> population() { return Collections.unmodifiableList(population); }
}
