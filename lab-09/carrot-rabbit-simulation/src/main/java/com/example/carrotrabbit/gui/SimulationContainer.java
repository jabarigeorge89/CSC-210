package com.example.carrotrabbit.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * The second card of the window: the painted field in the centre, the rabbit
 * population graph on the right, and Pause/Resume and Back to Setup buttons
 * across the top.  Its 50 ms Swing timer is the simulation's clock — every
 * tick it steps the ecosystem, appends the rabbit count to the graph and
 * repaints both.
 */
public class SimulationContainer extends JPanel {

    /** Width of the field the rabbits run around in, in pixels. */
    static final int SIM_WIDTH = 800;
    /** Height of the field, in pixels. */
    static final int SIM_HEIGHT = 600;
    /** Width of the graph column beside the field, in pixels. */
    static final int GRAPH_WIDTH = 300;
    /** Height of the graph column; the rabbit graph takes the top half. */
    static final int GRAPH_HEIGHT = 600;

    /** The painted field; it owns the ecosystem. */
    private final SimulationArea simArea;
    /** Rabbit population over time. */
    private final GraphPanel rabbitGraph;
    /** The 50 ms clock; created by startSimulation(). */
    private javax.swing.Timer mainTimer;
    /** Ticks so far; passed to the ecosystem so it can time the carrot refills. */
    private int tickCount = 0;

    /**
     * Lays out the field, the graph and the buttons, and builds a fresh
     * ecosystem with the chosen settings.  Nothing moves until
     * {@link #startSimulation()} is called.
     *
     * @param initRabbits    how many rabbits to scatter at the start
     * @param carrotMax      how many carrots each refill scatters
     * @param carrotInterval ticks between carrot refills
     * @param backToSetup    what the Back to Setup button does after stopping the timer
     */
    public SimulationContainer(int initRabbits, int carrotMax, int carrotInterval, Runnable backToSetup) {
        setLayout(new BorderLayout());

        simArea = new SimulationArea(SIM_WIDTH, SIM_HEIGHT, initRabbits, carrotMax, carrotInterval);
        simArea.setPreferredSize(new Dimension(SIM_WIDTH, SIM_HEIGHT));
        add(simArea, BorderLayout.CENTER);

        JPanel graphContainer = new JPanel(new GridLayout(2, 1));
        rabbitGraph = new GraphPanel("Rabbits");
        rabbitGraph.setPreferredSize(new Dimension(GRAPH_WIDTH, GRAPH_HEIGHT / 2));
        graphContainer.add(rabbitGraph);
        add(graphContainer, BorderLayout.EAST);

        // Pause/resume and back-to-setup controls
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton pauseButton = new JButton("Pause");
        pauseButton.addActionListener(e -> {
            if (mainTimer.isRunning()) {
                mainTimer.stop();
                pauseButton.setText("Resume");
            } else {
                mainTimer.start();
                pauseButton.setText("Pause");
            }
        });
        JButton backButton = new JButton("Back to Setup");
        backButton.addActionListener(e -> {
            mainTimer.stop();
            backToSetup.run();
        });
        buttonPanel.add(pauseButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.NORTH);
    }

    /**
     * Starts the 50 ms timer.  Each tick steps the ecosystem, records the
     * rabbit count on the graph and repaints the field and the graph.
     */
    public void startSimulation() {
        mainTimer = new javax.swing.Timer(50, e -> {
            tickCount++;
            simArea.updateSimulation(tickCount);
            rabbitGraph.updateData(tickCount, simArea.getRabbitCount());
            simArea.repaint();
            rabbitGraph.repaint();
        });
        mainTimer.start();
    }
}
