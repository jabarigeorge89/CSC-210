/**
 * Entry point of the Interactive Continuous Logistic Growth program
 * (Lab 09, step 2).
 *
 * <p>{@link com.example.interactivelogistic.InteractiveLogisticGrowth} is the
 * window: three sliders for the growth rate r, the carrying capacity K and
 * the starting population x₀, above a graph of the population over time.
 * The graph is {@code gui.LogisticPanel}; the numbers it draws come from
 * {@code model.LogisticModel}, which integrates dx/dt = r·x·(1 − x/K) with
 * Euler's method and has no Swing in it, so the unit tests can step the
 * model without a display.
 */
package com.example.interactivelogistic;
