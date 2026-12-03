package com.example.rabbitdiscrete;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import com.example.rabbitdiscrete.gui.GraphPanel;
import com.example.rabbitdiscrete.model.Ecosystem;

/**
 * Discrete rabbit simulation (lab 09, step 3).  Each generation every rabbit
 * forages for one carrot from a fixed supply, burns half a unit of energy,
 * dies if it has none left, and pairs off to breed if it has two or more.
 * The window plots the population generation by generation and lets you play,
 * step or reset the run, change its speed, and export the numbers as CSV or
 * the graph as a PNG — so you can hold it next to the continuous model and
 * see where the two agree and where they diverge.
 *
 * <p>The rules live in {@link com.example.rabbitdiscrete.model.Ecosystem} and
 * have no Swing in them; the plot is a {@link GraphPanel}; this class is the
 * controls and the timer.  The README's "Project layout" section maps the
 * packages.
 */
public class RabbitDiscreteSimulationGUI extends JFrame {

    // Simulation state
    /** The model being stepped; rebuilt on Reset from the two text fields. */
    private Ecosystem ecosystem;

    // GUI Components
    /** The population-over-generations plot; it also keeps the history the CSV export writes. */
    private final GraphPanel graphPanel;
    /** "Initial Population", read on Reset. */
    private final JTextField initialPopulationField;
    /** "Carrot Supply/Gen", read on Reset. */
    private final JTextField carrotSupplyField;
    /** Play / Pause toggle. */
    private final JButton playButton;
    /** Advances exactly one generation. */
    private final JButton stepButton;
    /** Stops the run and rebuilds the ecosystem from the fields. */
    private final JButton resetButton;
    /** Writes a Generation,Population CSV file. */
    private final JButton exportDataButton;
    /** Saves the plot as a PNG file. */
    private final JButton exportGraphButton;
    /** Right is faster: the timer delay is 2100 − value milliseconds. */
    private final JSlider speedSlider;

    // Timer for running simulation steps — use javax.swing.Timer explicitly.
    /** Fires one generation per tick while playing. */
    private javax.swing.Timer simulationTimer;
    /** Whether the timer is running. */
    private boolean isRunning = false;

    /** Builds the window, shows it, and resets the simulation to the defaults (50 rabbits, 100 carrots). */
    public RabbitDiscreteSimulationGUI() {
        super("Rabbit Simulation GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        graphPanel = new GraphPanel();
        graphPanel.setPreferredSize(new Dimension(800, 600));
        add(graphPanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout());

        controlPanel.add(new JLabel("Initial Population:"));
        initialPopulationField = new JTextField("50", 5);
        controlPanel.add(initialPopulationField);

        controlPanel.add(new JLabel("Carrot Supply/Gen:"));
        carrotSupplyField = new JTextField("100", 5);
        controlPanel.add(carrotSupplyField);

        playButton = new JButton("Play");
        controlPanel.add(playButton);

        stepButton = new JButton("Step");
        controlPanel.add(stepButton);

        resetButton = new JButton("Reset");
        controlPanel.add(resetButton);

        // Speed slider: slider right = faster (lower delay).
        // Actual timer delay = 2100 - sliderValue, so value=2000 → 100 ms (fast),
        // value=100 → 2000 ms (slow).
        controlPanel.add(new JLabel("Speed:"));
        speedSlider = new JSlider(JSlider.HORIZONTAL, 100, 2000, 1000);
        speedSlider.setMajorTickSpacing(400);
        speedSlider.setMinorTickSpacing(100);
        speedSlider.setPaintTicks(true);
        speedSlider.setPaintLabels(false); // raw ms values are misleading here
        // Wrap the slider with direction labels so the fast/slow ends are obvious.
        JPanel speedPanel = new JPanel(new BorderLayout());
        speedPanel.add(new JLabel(" Slow "), BorderLayout.WEST);
        speedPanel.add(speedSlider, BorderLayout.CENTER);
        speedPanel.add(new JLabel(" Fast "), BorderLayout.EAST);
        controlPanel.add(speedPanel);

        exportDataButton = new JButton("Export Data");
        controlPanel.add(exportDataButton);

        exportGraphButton = new JButton("Export Graph");
        controlPanel.add(exportGraphButton);

        add(controlPanel, BorderLayout.SOUTH);

        playButton.addActionListener(e -> togglePlay());
        stepButton.addActionListener(e -> stepSimulation());
        resetButton.addActionListener(e -> resetSimulation());
        exportDataButton.addActionListener(e -> exportData());
        exportGraphButton.addActionListener(e -> exportGraph());
        // Slider far-right = high value = low delay = fast.
        speedSlider.addChangeListener(e -> simulationTimer.setDelay(2100 - speedSlider.getValue()));

        simulationTimer = new javax.swing.Timer(2100 - speedSlider.getValue(), e -> stepSimulation());

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        resetSimulation();
    }

    private void togglePlay() {
        if (isRunning) {
            simulationTimer.stop();
            playButton.setText("Play");
            isRunning = false;
        } else {
            simulationTimer.start();
            playButton.setText("Pause");
            isRunning = true;
        }
    }

    private void stepSimulation() {
        if (ecosystem != null) {
            ecosystem.simulateGeneration();
            graphPanel.addPoint(ecosystem.getPopulation());
        }
    }

    private void resetSimulation() {
        simulationTimer.stop();
        isRunning = false;
        playButton.setText("Play");
        graphPanel.clear();

        int initialPopulation = parseIntField(initialPopulationField, 50);
        int carrotSupply      = parseIntField(carrotSupplyField, 100);

        ecosystem = new Ecosystem(initialPopulation, carrotSupply);
        graphPanel.addPoint(ecosystem.getPopulation());
    }

    // Parses a positive integer from a text field; shows an error and restores the
    // default value if the input is missing or invalid.
    private int parseIntField(JTextField field, int defaultValue) {
        try {
            int val = Integer.parseInt(field.getText().trim());
            if (val <= 0) throw new NumberFormatException();
            return val;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "'" + field.getText() + "' is not a valid positive integer. "
                    + "Using default: " + defaultValue);
            field.setText(String.valueOf(defaultValue));
            return defaultValue;
        }
    }

    private void exportData() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
                writer.println("Generation,Population");
                List<Integer> populationHistory = graphPanel.getHistory();
                for (int i = 0; i < populationHistory.size(); i++) {
                    writer.println(i + "," + populationHistory.get(i));
                }
                JOptionPane.showMessageDialog(this, "Data exported successfully.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error exporting data: " + e.getMessage());
            }
        }
    }

    private void exportGraph() {
        BufferedImage image = new BufferedImage(
                graphPanel.getWidth(), graphPanel.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        graphPanel.paint(g2);
        g2.dispose();
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ImageIO.write(image, "png", chooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Graph exported successfully.");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error exporting graph: " + e.getMessage());
            }
        }
    }

    /**
     * Opens the window on the Swing event thread.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(RabbitDiscreteSimulationGUI::new);
    }
}
