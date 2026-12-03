package com.example.carrotrabbit;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.example.carrotrabbit.gui.SetupPanel;
import com.example.carrotrabbit.gui.SimulationContainer;

/**
 * Carrot–rabbit agent simulation (lab 09, steps 12 and 13).  Rabbits wander
 * an 800 × 600 field, eat the carrots they bump into and breed when they do;
 * the carrots are refilled every so many ticks.  A graph beside the field
 * plots the rabbit population tick by tick, so you can watch an agent-based
 * model trace out the logistic curve the lab's equations predict — and, by
 * changing {@code rabbitCarryingCapacity} in the model, watch it stop doing so.
 *
 * <p>The window is a {@link CardLayout} with two cards: a {@link SetupPanel}
 * that asks for the initial rabbits, carrot maximum and refill interval, and a
 * {@link SimulationContainer} that runs the simulation on a 50 ms Swing timer
 * once Play is pressed.  The rules themselves live in
 * {@link com.example.carrotrabbit.model.Ecosystem} and have no Swing in them;
 * the README's "Project layout" section maps the packages.
 */
public class CarrotRabbitSimulation extends JFrame {

    /** Initial rabbits from the last press of Play (the setup form shows these defaults). */
    private int initialRabbits = 5;
    /** Carrots per refill from the last press of Play. */
    private int carrotMax = 20;
    /** Ticks between refills from the last press of Play. */
    private int carrotRefillInterval = 500;

    /** Flips between the setup card and the simulation card. */
    private final CardLayout cardLayout = new CardLayout();
    /** Holds the two cards. */
    private final JPanel cards = new JPanel(cardLayout);

    /** The first card; its Play button calls startSimulation. */
    private final SetupPanel setupPanel = new SetupPanel(this::startSimulation);
    /** The current run's card; a new one is built on every Play. */
    private SimulationContainer simContainer;

    /** Builds the window with the setup card showing and makes it visible. */
    public CarrotRabbitSimulation() {
        super("Ecosystem Simulation");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        cards.add(setupPanel, "Setup");
        getContentPane().add(cards);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * What the Play button does: remembers the settings, builds a fresh
     * simulation card with them, switches to it and starts its timer.
     *
     * @param initialRabbits       how many rabbits to scatter at the start
     * @param carrotMax            how many carrots each refill scatters
     * @param carrotRefillInterval ticks between carrot refills
     */
    private void startSimulation(int initialRabbits, int carrotMax, int carrotRefillInterval) {
        this.initialRabbits = initialRabbits;
        this.carrotMax = carrotMax;
        this.carrotRefillInterval = carrotRefillInterval;
        simContainer = new SimulationContainer(this.initialRabbits, this.carrotMax,
                this.carrotRefillInterval, this::showSetup);
        cards.add(simContainer, "Simulation");
        cardLayout.show(cards, "Simulation");
        simContainer.startSimulation();
        pack();
    }

    /** What the Back to Setup button does once the simulation timer has stopped. */
    private void showSetup() {
        cardLayout.show(cards, "Setup");
    }

    /**
     * Opens the window on the Swing event thread.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CarrotRabbitSimulation::new);
    }
}
