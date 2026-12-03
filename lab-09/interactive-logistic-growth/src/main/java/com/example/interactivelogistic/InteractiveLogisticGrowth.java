package com.example.interactivelogistic;

import javax.swing.*;
import java.awt.*;
import java.util.Hashtable;

import com.example.interactivelogistic.gui.LogisticPanel;

/**
 * InteractiveLogisticGrowth — the continuous logistic model with sliders
 * (Lab 09, step 2).
 *
 * <p>Step 2 asks you to change the starting values in
 * {@code sketches/ContinuousLogisticGrowth.java} and recompile to see how the
 * continuous model behaves.  This window does the same thing live: three
 * sliders set the growth rate r (0–2), the carrying capacity K (0.01–3) and
 * the starting population x₀ (0–1), and the graph above them redraws at
 * once.  Watch whether the curve is ever chaotic like the discrete map,
 * whether it always settles at K, and what happens when x₀ starts above K.
 *
 * <p>This class is only the window and its sliders.  The equation lives in
 * {@code model.LogisticModel}; the graph is {@code gui.LogisticPanel}.
 * Build, run and test with Maven — see the README.
 */
@SuppressWarnings("serial")
public class InteractiveLogisticGrowth extends JFrame {
    /** The graph; the sliders push new parameter values into it. */
    private LogisticPanel graphPanel;

    /**
     * Builds the 900×650 window: the graph in the centre and the three
     * labelled sliders stacked underneath.  Each slider works in integer
     * hundredths (0–200 means 0.00–2.00) because {@link JSlider} only holds
     * ints; the listeners divide by 100 before handing the value to the
     * panel.
     */
    public InteractiveLogisticGrowth() {
        setTitle("Interactive Continuous Logistic Growth");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 650);
        setLayout(new BorderLayout());

        graphPanel = new LogisticPanel();
        add(graphPanel, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(3, 1));

        // Growth rate r: range 0–200 representing 0.00–2.00
        JSlider rSlider = new JSlider(0, 200, 100);
        rSlider.setLabelTable(makeDecimalLabels(0, 200, 50, 0.01));
        rSlider.setMajorTickSpacing(50);
        rSlider.setMinorTickSpacing(10);
        rSlider.setPaintTicks(true);
        rSlider.setPaintLabels(true);
        rSlider.addChangeListener(e -> graphPanel.setR(rSlider.getValue() / 100.0));
        controlPanel.add(labeled("Growth rate r", rSlider));

        // Carrying capacity K: range 0–300 representing 0.00–3.00
        JSlider kSlider = new JSlider(0, 300, 100);
        kSlider.setLabelTable(makeDecimalLabels(0, 300, 100, 0.01));
        kSlider.setMajorTickSpacing(100);
        kSlider.setMinorTickSpacing(25);
        kSlider.setPaintTicks(true);
        kSlider.setPaintLabels(true);
        // Guard K > 0 to avoid division by zero in the logistic formula.
        kSlider.addChangeListener(e -> graphPanel.setK(Math.max(0.01, kSlider.getValue() / 100.0)));
        controlPanel.add(labeled("Carrying capacity K", kSlider));

        // Initial population x₀: range 0–100 representing 0.00–1.00
        JSlider x0Slider = new JSlider(0, 100, 10);
        x0Slider.setLabelTable(makeDecimalLabels(0, 100, 25, 0.01));
        x0Slider.setMajorTickSpacing(25);
        x0Slider.setMinorTickSpacing(5);
        x0Slider.setPaintTicks(true);
        x0Slider.setPaintLabels(true);
        x0Slider.addChangeListener(e -> graphPanel.setX0(x0Slider.getValue() / 100.0));
        controlPanel.add(labeled("Initial population x₀", x0Slider));

        add(controlPanel, BorderLayout.SOUTH);
    }

    /**
     * Builds a label table mapping integer slider values to displayed decimal
     * strings, so a slider that counts 0–200 shows 0.00 … 2.00.
     *
     * @param min   the slider's minimum
     * @param max   the slider's maximum
     * @param step  the spacing between labelled ticks, in slider units
     * @param scale what one slider unit is worth (0.01 here)
     * @return the table {@link JSlider#setLabelTable} expects
     */
    private static Hashtable<Integer, JLabel> makeDecimalLabels(int min, int max, int step, double scale) {
        Hashtable<Integer, JLabel> t = new Hashtable<>();
        for (int v = min; v <= max; v += step) {
            t.put(v, new JLabel(String.format("%.2f", v * scale)));
        }
        return t;
    }

    /**
     * Puts a text label to the left of a slider.
     *
     * @param text   the label
     * @param slider the slider it describes
     * @return a panel holding both
     */
    private JPanel labeled(String text, JSlider slider) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(text), BorderLayout.WEST);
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
        SwingUtilities.invokeLater(() -> new InteractiveLogisticGrowth().setVisible(true));
    }
}
