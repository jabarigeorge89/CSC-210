/**
 * The Swing side of the carrot–rabbit simulation: everything that imports
 * {@code java.awt} or {@code javax.swing}.
 *
 * <p>{@link com.example.carrotrabbit.gui.SetupPanel} is the first card (three
 * numbers and a Play button); {@link com.example.carrotrabbit.gui.SimulationContainer}
 * is the second, holding the painted field ({@code SimulationArea}), the
 * population graph ({@code GraphPanel}), the Pause and Back to Setup buttons
 * and the 50 ms timer that calls the model's {@code update(tick)}.  Only
 * {@code SimulationArea} touches the model, and only to paint it and step it.
 */
package com.example.carrotrabbit.gui;
