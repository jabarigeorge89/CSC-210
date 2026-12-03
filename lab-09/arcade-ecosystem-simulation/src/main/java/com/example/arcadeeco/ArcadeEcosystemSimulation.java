package com.example.arcadeeco;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.example.arcadeeco.gui.SetupPanel;
import com.example.arcadeeco.gui.SimulationContainer;

/**
 * Three-species agent simulation (lab 09, step 14): carrots, rabbits and
 * wolves on an 800 × 600 field.  Rabbits eat the carrots they bump into and
 * breed when they do; wolves eat the rabbits they bump into and breed when
 * they do; each species breeds by a logistic factor with its own carrying
 * capacity, and both animals die of old age.  Two graphs beside the field
 * plot the rabbit and wolf populations, so you can tune the parameters and
 * see how closely this agent-based run tracks the smooth curves of the
 * multispecies differential-equation model.
 *
 * <p>The window is a {@link CardLayout} with two cards: a {@link SetupPanel}
 * that asks for the initial rabbits and wolves, the carrot maximum and the
 * refill interval, and a {@link SimulationContainer} that runs the simulation
 * on a 50 ms Swing timer once Play is pressed.  The rules themselves live in
 * {@link com.example.arcadeeco.model.Ecosystem} and have no Swing in them;
 * the README's "Project layout" section maps the packages.
 */
public class ArcadeEcosystemSimulation extends JFrame {

    /** Initial rabbits from the last press of Play (the setup form shows these defaults). */
    private int initialRabbits = 5;
    /** Initial wolves from the last press of Play. */
    private int initialWolves  = 3;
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
    public ArcadeEcosystemSimulation() {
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
     * @param initialWolves        how many wolves to scatter at the start
     * @param carrotMax            how many carrots each refill scatters
     * @param carrotRefillInterval ticks between carrot refills
     */
    private void startSimulation(int initialRabbits, int initialWolves,
                                 int carrotMax, int carrotRefillInterval) {
        this.initialRabbits       = initialRabbits;
        this.initialWolves        = initialWolves;
        this.carrotMax            = carrotMax;
        this.carrotRefillInterval = carrotRefillInterval;
        simContainer = new SimulationContainer(
                this.initialRabbits, this.initialWolves, this.carrotMax, this.carrotRefillInterval,
                this::showSetup);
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
        SwingUtilities.invokeLater(ArcadeEcosystemSimulation::new);
    }
}
