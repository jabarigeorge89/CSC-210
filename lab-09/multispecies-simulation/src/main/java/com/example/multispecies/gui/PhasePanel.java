package com.example.multispecies.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import com.example.multispecies.model.MultispeciesModel;

/**
 * Phase plot of one simulation run: every time step becomes a dot at
 * (rabbits, wolves), coloured by the carrot population at that moment
 * (green = few carrots, red = many).
 *
 * <p>Where the time-series plot shows <em>when</em> each population rose and
 * fell, this plot shows the path the system traced through its state space
 * — a spiral that tightens into a point means the populations settled; a
 * closed loop would mean they cycle forever.  The panel keeps references to
 * the model's live series, so an open phase window shows the latest run
 * after "Run Simulation" is pressed again and the window repaints.
 */
@SuppressWarnings("serial")
public class PhasePanel extends JPanel {
    /** The run being plotted: live views of the model's three series. */
    private final List<Double> rabbits, wolves, carrots;

    /**
     * Creates a 520×520 phase plot over the three series of one run, as
     * returned by {@link MultispeciesModel#rabbits()},
     * {@link MultispeciesModel#wolves()} and {@link MultispeciesModel#carrots()}.
     *
     * @param R the rabbit series (x-axis)
     * @param W the wolf series (y-axis)
     * @param C the carrot series (colour)
     */
    public PhasePanel(List<Double> R, List<Double> W, List<Double> C) {
        this.rabbits = R;
        this.wolves  = W;
        this.carrots = C;
        setPreferredSize(new Dimension(520, 520));
    }

    /**
     * Paints the grid, axes and the coloured scatter of (R, W) points.  Both
     * axes run to 1.1 × the series' maximum; carrots above 2.0 are shown as
     * fully red.
     *
     * @param g the panel's graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 60, right = 20, top = 40, bottom = 55;
        int plotW = getWidth()  - left - right;
        int plotH = getHeight() - top  - bottom;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Dynamic axis range
        double maxR = rabbits.stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        double maxW = wolves.stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        maxR = Math.max(maxR * 1.1, 0.1);
        maxW = Math.max(maxW * 1.1, 0.1);

        // Grid lines and axis ticks
        g2.setFont(g2.getFont().deriveFont(11f));
        for (int i = 0; i <= 4; i++) {
            // X ticks (rabbits)
            double xVal = i * maxR / 4.0;
            int tx = left + (int)(xVal / maxR * plotW);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(tx, top, tx, top + plotH);
            g2.setColor(Color.BLACK);
            g2.drawLine(tx, top + plotH, tx, top + plotH + 4);
            g2.drawString(String.format("%.2f", xVal), tx - 10, top + plotH + 18);

            // Y ticks (wolves)
            double yVal = i * maxW / 4.0;
            int ty = top + plotH - (int)(yVal / maxW * plotH);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, ty, left + plotW, ty);
            g2.setColor(Color.BLACK);
            g2.drawLine(left - 4, ty, left, ty);
            g2.drawString(String.format("%.2f", yVal), left - 42, ty + 4);
        }

        // Axes
        g2.setColor(Color.BLACK);
        g2.drawLine(left, top + plotH, left + plotW, top + plotH);
        g2.drawLine(left, top, left, top + plotH);

        // Axis labels
        g2.drawString("Rabbits (R)", left + plotW / 2 - 30, getHeight() - 10);
        Graphics2D g2r = (Graphics2D) g2.create();
        g2r.rotate(-Math.PI / 2, 14, top + plotH / 2);
        g2r.drawString("Wolves (W)", 14 - 35, top + plotH / 2 + 4);
        g2r.dispose();

        // Title
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
        g2.drawString("Phase Plot — Carrots encoded as colour (green→red = low→high)",
                      left, top - 10);

        // Phase-space scatter
        for (int i = 0; i < rabbits.size(); i++) {
            double r = Math.min(rabbits.get(i), maxR);
            double w = Math.min(wolves.get(i),  maxW);
            double c = Math.min(carrots.get(i), 2.0);

            int x = left + (int)(r / maxR * plotW);
            int y = top  + plotH - (int)(w / maxW * plotH);

            float hue = (float)(0.33 * (1.0 - c / 2.0));
            g2.setColor(Color.getHSBColor(hue, 1f, 1f));
            g2.fillRect(x, y, 2, 2);
        }
    }
}
