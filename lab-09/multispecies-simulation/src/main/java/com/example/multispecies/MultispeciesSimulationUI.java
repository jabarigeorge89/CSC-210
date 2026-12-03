package com.example.multispecies;

import javax.swing.*;
import java.awt.*;

import com.example.multispecies.gui.PhasePanel;
import com.example.multispecies.gui.SimulationPanel;
import com.example.multispecies.model.MultispeciesModel;

/**
 * MultispeciesSimulationUI — the three-species continuous model with sliders
 * and a phase plot (Lab 09, steps 11 and 14).
 *
 * <p>Step 11 asks you to edit the starting values in
 * {@code sketches/MultispeciesContinuousSimulation.java} and recompile to see
 * how carrots, rabbits and wolves respond to one another.  This window does
 * it live: ten sliders down the right-hand side set each species' growth
 * rate and carrying capacity and the four interaction coefficients, "Run
 * Simulation" recomputes the curves, "Show Phase Plot" opens the same run as
 * rabbits-against-wolves, and "Reset to Defaults" puts every slider back.
 * In step 14 it is the prediction you try to match with the agent-based
 * {@code ArcadeEcosystemSimulation}.
 *
 * <p>This class is only the window and its controls.  The equations live in
 * {@code model.MultispeciesModel}; the two plots are
 * {@code gui.SimulationPanel} and {@code gui.PhasePanel}.  Build, run and
 * test with Maven — see the README.
 */
@SuppressWarnings("serial")
public class MultispeciesSimulationUI extends JFrame {
    /** The time-series plot; it owns the model the sliders write to. */
    private SimulationPanel simPanel;

    // Slider fields kept as instance variables so the reset button can restore defaults.
    /** Growth-rate sliders r_C, r_R, r_W. */
    private JSlider rCSlider, rRSlider, rWSlider;
    /** Carrying-capacity sliders K_C, K_R, K_W. */
    private JSlider kCSlider, kRSlider, kWSlider;
    /** Interaction-coefficient sliders a, b, c, d. */
    private JSlider aSlider, bSlider, cSlider, dSlider;

    /**
     * Builds and shows the window: the time-series plot in the centre, three
     * titled groups of sliders (growth rates, carrying capacities,
     * interaction terms) and the three buttons stacked on the right.  Sliders
     * work in integer hundredths, so a slider at 150 means 1.50; each
     * listener divides by 100 and writes the value into the model.
     */
    public MultispeciesSimulationUI() {
        setTitle("Multispecies Continuous Simulation with Sliders and Phase Plot");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        simPanel = new SimulationPanel();
        add(simPanel, BorderLayout.CENTER);
        MultispeciesModel model = simPanel.model();

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));

        // --- Growth Rates ---
        JPanel growthPanel = new JPanel();
        growthPanel.setLayout(new BoxLayout(growthPanel, BoxLayout.Y_AXIS));
        growthPanel.setBorder(BorderFactory.createTitledBorder("Growth Rates"));

        rCSlider = makeSlider(10, 300, 150, val -> model.setRC(val / 100.0));
        rRSlider = makeSlider(10, 300, 100, val -> model.setRR(val / 100.0));
        rWSlider = makeSlider(10, 200,  50, val -> model.setRW(val / 100.0));
        growthPanel.add(wrapSlider("r_C", rCSlider));
        growthPanel.add(wrapSlider("r_R", rRSlider));
        growthPanel.add(wrapSlider("r_W", rWSlider));
        controlPanel.add(growthPanel);

        // --- Carrying Capacities ---
        JPanel capacityPanel = new JPanel();
        capacityPanel.setLayout(new BoxLayout(capacityPanel, BoxLayout.Y_AXIS));
        capacityPanel.setBorder(BorderFactory.createTitledBorder("Carrying Capacities"));

        kCSlider = makeSlider(10, 300, 100, val -> model.setKC(val / 100.0));
        kRSlider = makeSlider(10, 300, 100, val -> model.setKR(val / 100.0));
        kWSlider = makeSlider(10, 300, 100, val -> model.setKW(val / 100.0));
        capacityPanel.add(wrapSlider("K_C", kCSlider));
        capacityPanel.add(wrapSlider("K_R", kRSlider));
        capacityPanel.add(wrapSlider("K_W", kWSlider));
        controlPanel.add(capacityPanel);

        // --- Interaction Terms ---
        JPanel interactionPanel = new JPanel();
        interactionPanel.setLayout(new BoxLayout(interactionPanel, BoxLayout.Y_AXIS));
        interactionPanel.setBorder(BorderFactory.createTitledBorder("Interaction Terms"));

        aSlider = makeSlider(10, 300, 120, val -> model.setA(val / 100.0));
        bSlider = makeSlider(10, 300,  60, val -> model.setB(val / 100.0));
        cSlider = makeSlider(10, 300,  70, val -> model.setC(val / 100.0));
        dSlider = makeSlider(10, 300,  40, val -> model.setD(val / 100.0));
        interactionPanel.add(wrapSlider("a (R eats C)",     aSlider));
        interactionPanel.add(wrapSlider("b (R gains from C)", bSlider));
        interactionPanel.add(wrapSlider("c (W eats R)",     cSlider));
        interactionPanel.add(wrapSlider("d (W gains from R)", dSlider));
        controlPanel.add(interactionPanel);

        // --- Buttons ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton rerun = new JButton("Run Simulation");
        rerun.addActionListener(e -> { simPanel.simulate(); simPanel.repaint(); });
        buttonPanel.add(rerun);

        JButton plotPhase = new JButton("Show Phase Plot");
        plotPhase.addActionListener(e -> {
            simPanel.simulate();
            simPanel.repaint();
            PhasePanel phase = new PhasePanel(model.rabbits(), model.wolves(), model.carrots());
            JFrame pf = new JFrame("Phase Plot (Rabbits vs. Wolves, Carrots as colour)");
            pf.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            pf.setContentPane(phase);
            pf.pack();
            pf.setLocationRelativeTo(null);
            pf.setVisible(true);
        });
        buttonPanel.add(plotPhase);

        // Reset sliders to defaults in-place rather than recreating the whole window.
        JButton reset = new JButton("Reset to Defaults");
        reset.addActionListener(e -> {
            rCSlider.setValue(150); rRSlider.setValue(100); rWSlider.setValue(50);
            kCSlider.setValue(100); kRSlider.setValue(100); kWSlider.setValue(100);
            aSlider.setValue(120);  bSlider.setValue(60);
            cSlider.setValue(70);   dSlider.setValue(40);
            simPanel.simulate();
            simPanel.repaint();
        });
        buttonPanel.add(reset);

        controlPanel.add(buttonPanel);
        add(controlPanel, BorderLayout.EAST);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /**
     * Creates a configured JSlider without a label wrapper.  Tick labels are
     * suppressed because they would show raw integers; {@link #wrapSlider}
     * adds a label with the real decimal value instead.
     *
     * @param min    the smallest slider value, in hundredths
     * @param max    the largest slider value, in hundredths
     * @param init   the starting value, in hundredths
     * @param update called with the new integer value whenever the slider moves
     * @return the slider
     */
    private JSlider makeSlider(int min, int max, int init,
                               java.util.function.IntConsumer update) {
        JSlider slider = new JSlider(min, max, init);
        slider.setPaintTicks(true);
        slider.setMajorTickSpacing((max - min) / 5);
        slider.setMinorTickSpacing((max - min) / 10);
        // Suppress raw integer tick labels — the value label above shows the real value.
        slider.setPaintLabels(false);
        slider.addChangeListener(e -> update.accept(slider.getValue()));
        return slider;
    }

    /**
     * Wraps a slider in a panel with a live-updating decimal value label,
     * e.g. "r_C = 1.50".
     *
     * @param labelText the parameter's name
     * @param slider    the slider to wrap
     * @return a panel holding the label above the slider
     */
    private JPanel wrapSlider(String labelText, JSlider slider) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel valueLabel = new JLabel(
                String.format("%s = %.2f", labelText, slider.getValue() / 100.0));
        panel.add(valueLabel, BorderLayout.NORTH);
        slider.addChangeListener(e ->
                valueLabel.setText(String.format("%s = %.2f",
                        labelText, slider.getValue() / 100.0)));
        panel.add(slider, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Application entry point: opens the window on the Swing event dispatch
     * thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MultispeciesSimulationUI::new);
    }
}
