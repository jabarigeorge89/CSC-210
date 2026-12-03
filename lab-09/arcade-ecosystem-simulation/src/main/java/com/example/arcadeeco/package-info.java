/**
 * Three-species arcade ecosystem (lab 09, step 14): carrots, rabbits and
 * wolves as moving agents.
 *
 * <p>This package holds only the window,
 * {@link com.example.arcadeeco.ArcadeEcosystemSimulation}, whose {@code main}
 * starts the GUI on the Swing event thread.  The rules — how rabbits and
 * wolves move, eat, breed and die, and when the carrots come back — are in
 * {@link com.example.arcadeeco.model} and contain no Swing, which is what lets
 * the tests step the simulation thousands of ticks without a screen.  The
 * setup form, the painted field and the two population graphs are in
 * {@link com.example.arcadeeco.gui}.
 */
package com.example.arcadeeco;
