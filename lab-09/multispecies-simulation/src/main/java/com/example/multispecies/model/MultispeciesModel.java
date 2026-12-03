package com.example.multispecies.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Three coupled populations — carrots C, rabbits R and wolves W — stepped
 * through time with Euler's method:
 *
 * <pre>
 *   dC/dt = r_C · C · (1 − C/K_C) − a · C · R
 *   dR/dt = r_R · R · (1 − R/K_R) + b · C · R − c · R · W
 *   dW/dt = r_W · W · (1 − W/K_W) + d · R · W
 * </pre>
 *
 * <p>Each species on its own would grow logistically toward its carrying
 * capacity, exactly as in the single-species model.  The extra terms couple
 * them: rabbits meeting carrots (the product C·R) remove carrots at rate a
 * and add rabbits at rate b; wolves meeting rabbits (R·W) remove rabbits at
 * rate c and add wolves at rate d.  A change to one species therefore
 * reaches the others a step or two later, which is what makes the curves in
 * the window worth tuning.
 *
 * <p>{@link #simulate()} starts every run from the same populations
 * ({@link #INITIAL_C}, {@link #INITIAL_R}, {@link #INITIAL_W}) and walks to
 * {@link #T_MAX} in steps of {@link #DT}, recording all three series for the
 * panels in the {@code gui} package; {@link #step} is the single Euler step
 * it repeats.  The ten setters are what the sliders call.  Nothing here
 * imports Swing, so the unit tests run the model headless.
 */
public final class MultispeciesModel {

    /** Euler time step. */
    public static final double DT = 0.01;
    /** The simulation runs from t = 0 to this time. */
    public static final double T_MAX = 50;
    /** Carrot population every run starts from. */
    public static final double INITIAL_C = 0.9;
    /** Rabbit population every run starts from. */
    public static final double INITIAL_R = 0.5;
    /** Wolf population every run starts from. */
    public static final double INITIAL_W = 0.2;

    // Growth rate and carrying capacity, one pair per species.
    private double rC = 1.5, KC = 1.0;
    private double rR = 1.0, KR = 1.0;
    private double rW = 0.5, KW = 1.0;

    // Interaction coefficients — distinct names prevent shadowing by local
    // population variables inside simulate().
    private double a = 1.2, b = 0.6, c = 0.7, d = 0.4;

    private final ArrayList<Double> C = new ArrayList<>();
    private final ArrayList<Double> R = new ArrayList<>();
    private final ArrayList<Double> W = new ArrayList<>();

    /**
     * Creates the model with the default parameters (the sliders' starting
     * positions).  The series are empty until the first {@link #simulate()};
     * the panel calls it in its constructor.
     */
    public MultispeciesModel() {}

    /**
     * Recomputes all three series: from (C, R, W) = (0.9, 0.5, 0.2) at t = 0,
     * repeatedly applies {@link #step} with {@link #DT} until t passes
     * {@link #T_MAX}, recording the populations before each step.  The
     * starting populations are fixed; the sliders change only the rates.
     */
    public void simulate() {
        C.clear(); R.clear(); W.clear();

        // Use distinct names (cPop, rPop, wPop) so they never shadow the
        // interaction-coefficient fields a, b, c, d above.
        double cPop = INITIAL_C, rPop = INITIAL_R, wPop = INITIAL_W;
        double t = 0;

        while (t <= T_MAX) {
            C.add(cPop);
            R.add(rPop);
            W.add(wPop);

            double[] next = step(cPop, rPop, wPop, DT);
            cPop = next[0];
            rPop = next[1];
            wPop = next[2];
            t += DT;
        }
    }

    /**
     * One Euler step of the three equations with the current parameters:
     * evaluates dC/dt, dR/dt and dW/dt at the given populations, multiplies
     * each by {@code dt} and adds it on.  Each result is clamped at zero —
     * a population cannot be negative, however far a step overshoots — and
     * a species at zero stays at zero, because every term in its equation
     * has the population itself as a factor.
     *
     * @param cPop carrots now
     * @param rPop rabbits now
     * @param wPop wolves now
     * @param dt   the step length in time
     * @return {@code {carrots, rabbits, wolves}} after the step
     */
    public double[] step(double cPop, double rPop, double wPop, double dt) {
        double dc = rC * cPop * (1 - cPop / KC) - a * cPop * rPop;
        double dr = rR * rPop * (1 - rPop / KR) + b * cPop * rPop - c * rPop * wPop;
        // Note: the logistic self-growth term (rW * wPop * (1 - wPop/KW)) means
        // wolves sustain a population even when rabbits go to zero.  A stricter
        // Lotka-Volterra predator model would replace it with a death term
        // (-mW * wPop) so that wolves die out without prey.
        double dw = rW * wPop * (1 - wPop / KW) + d * rPop * wPop;

        return new double[] {
            Math.max(0, cPop + dc * dt),
            Math.max(0, rPop + dr * dt),
            Math.max(0, wPop + dw * dt)
        };
    }

    /**
     * Sets r_C, how fast carrots grow when there are few of them (default 1.5).
     *
     * @param rC the carrots' intrinsic growth rate
     */
    public void setRC(double rC) { this.rC = rC; }

    /**
     * Sets r_R, how fast rabbits grow on their own (default 1.0).
     *
     * @param rR the rabbits' intrinsic growth rate
     */
    public void setRR(double rR) { this.rR = rR; }

    /**
     * Sets r_W, how fast wolves grow on their own (default 0.5).  Because
     * this term is logistic rather than a death rate, wolves persist even
     * with no rabbits to eat.
     *
     * @param rW the wolves' intrinsic growth rate
     */
    public void setRW(double rW) { this.rW = rW; }

    /**
     * Sets K_C, the carrot population the field can support by itself
     * (default 1.0).
     *
     * @param KC the carrots' carrying capacity, greater than zero
     */
    public void setKC(double KC) { this.KC = KC; }

    /**
     * Sets K_R, the rabbit carrying capacity (default 1.0).
     *
     * @param KR the rabbits' carrying capacity, greater than zero
     */
    public void setKR(double KR) { this.KR = KR; }

    /**
     * Sets K_W, the wolf carrying capacity (default 1.0).
     *
     * @param KW the wolves' carrying capacity, greater than zero
     */
    public void setKW(double KW) { this.KW = KW; }

    /**
     * Sets a, the rate at which rabbits eat carrots: the carrot equation
     * loses a·C·R (default 1.2).
     *
     * @param a the carrot-loss coefficient
     */
    public void setA(double a) { this.a = a; }

    /**
     * Sets b, how much the rabbits gain from the carrots they eat: the
     * rabbit equation gains b·C·R (default 0.6).
     *
     * @param b the rabbit-gain coefficient
     */
    public void setB(double b) { this.b = b; }

    /**
     * Sets c, the rate at which wolves eat rabbits: the rabbit equation
     * loses c·R·W (default 0.7).
     *
     * @param c the rabbit-loss coefficient
     */
    public void setC(double c) { this.c = c; }

    /**
     * Sets d, how much the wolves gain from the rabbits they eat: the wolf
     * equation gains d·R·W (default 0.4).
     *
     * @param d the wolf-gain coefficient
     */
    public void setD(double d) { this.d = d; }

    /**
     * The carrot series of the last {@link #simulate()}, one value per time
     * step from t = 0.
     *
     * @return a read-only view of the carrot populations
     */
    public List<Double> carrots() { return Collections.unmodifiableList(C); }

    /**
     * The rabbit series of the last {@link #simulate()}.
     *
     * @return a read-only view of the rabbit populations
     */
    public List<Double> rabbits() { return Collections.unmodifiableList(R); }

    /**
     * The wolf series of the last {@link #simulate()}.
     *
     * @return a read-only view of the wolf populations
     */
    public List<Double> wolves() { return Collections.unmodifiableList(W); }
}
