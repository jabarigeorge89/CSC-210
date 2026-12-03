/**
 * The Swing side of the discrete rabbit simulation, apart from the window
 * itself: {@link com.example.rabbitdiscrete.gui.GraphPanel}, the
 * population-over-generations plot.  The panel keeps the history it draws, so
 * the window only has to hand it each generation's population and ask for the
 * list back when exporting a CSV.
 */
package com.example.rabbitdiscrete.gui;
