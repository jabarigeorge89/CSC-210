/**
 * Carrot–rabbit agent simulation (lab 09, steps 12 and 13).
 *
 * <p>This package holds only the window,
 * {@link com.example.carrotrabbit.CarrotRabbitSimulation}, whose {@code main}
 * starts the GUI on the Swing event thread.  The rules of the world — how
 * rabbits move, eat, breed and die, and when the carrots come back — are in
 * {@link com.example.carrotrabbit.model} and contain no Swing, which is what
 * lets the tests step the simulation thousands of ticks without a screen.
 * The setup form, the painted field and the population graph are in
 * {@link com.example.carrotrabbit.gui}.
 */
package com.example.carrotrabbit;
