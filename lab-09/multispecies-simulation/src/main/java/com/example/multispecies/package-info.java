/**
 * Entry point of the Multispecies Continuous Simulation (Lab 09, steps 11
 * and 14).
 *
 * <p>{@link com.example.multispecies.MultispeciesSimulationUI} is the
 * window: ten sliders for the growth rates, carrying capacities and
 * interaction coefficients of carrots, rabbits and wolves, beside a plot of
 * the three populations over time, with a button that opens a phase plot.
 * The plots are {@code gui.SimulationPanel} and {@code gui.PhasePanel}; the
 * numbers come from {@code model.MultispeciesModel}, which integrates the
 * three coupled equations with Euler's method and has no Swing in it, so the
 * unit tests can run it without a display.
 */
package com.example.multispecies;
