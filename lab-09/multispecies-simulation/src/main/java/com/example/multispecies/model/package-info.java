/**
 * The three-species model, with no Swing in it.
 *
 * <p>{@link com.example.multispecies.model.MultispeciesModel} holds the ten
 * parameters the window's sliders control, steps the coupled
 * carrot–rabbit–wolf equations forward with Euler's method from fixed
 * starting populations to
 * {@link com.example.multispecies.model.MultispeciesModel#T_MAX}, and keeps
 * the three series for the panels in the {@code gui} package to draw.
 * Because nothing here needs a display, the JUnit tests in
 * {@code src/test/java} run the model headless and check that populations
 * never go negative and that the default parameters settle to a steady state.
 */
package com.example.multispecies.model;
