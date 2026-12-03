/**
 * The Swing side of the arcade ecosystem: everything that imports
 * {@code java.awt} or {@code javax.swing}.
 *
 * <p>{@link com.example.arcadeeco.gui.SetupPanel} is the first card (four
 * numbers and a Play button); {@link com.example.arcadeeco.gui.SimulationContainer}
 * is the second, holding the painted field ({@code SimulationArea}), the two
 * population graphs ({@code GraphPanel}), the Pause and Back to Setup
 * buttons and the 50 ms timer that calls the model's {@code update(tick)}.
 * Only {@code SimulationArea} touches the model, and only to paint it and
 * step it.
 */
package com.example.arcadeeco.gui;
