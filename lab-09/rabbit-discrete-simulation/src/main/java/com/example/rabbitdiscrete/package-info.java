/**
 * Discrete rabbit simulation (lab 09, step 3): a population that changes in
 * whole generations, to hold next to the continuous model.
 *
 * <p>This package holds only the window,
 * {@link com.example.rabbitdiscrete.RabbitDiscreteSimulationGUI} — the
 * controls, the timer and the two export buttons — whose {@code main} starts
 * it on the Swing event thread.  The generation rules (forage, metabolize,
 * die, pair off and breed) are in {@link com.example.rabbitdiscrete.model}
 * and contain no Swing, which is what lets the tests run hundreds of
 * generations without a screen.  The plot is in
 * {@link com.example.rabbitdiscrete.gui}.
 */
package com.example.rabbitdiscrete;
