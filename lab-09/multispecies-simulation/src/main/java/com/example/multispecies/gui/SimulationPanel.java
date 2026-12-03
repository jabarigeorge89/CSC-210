package com.example.multispecies.gui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import com.example.multispecies.model.MultispeciesModel;

/**
 * Time-series plot of the three species: carrots (green), rabbits (blue) and
 * wolves (red) against time, on a y-axis that rescales to the tallest curve.
 *
 * <p>The panel owns the {@link MultispeciesModel}.  The window's sliders
 * change its parameters through {@link #model()} and its buttons call
 * {@link #simulate()} then {@code repaint()}; this panel only draws what the
 * model computed.
 */
@SuppressWarnings("serial")
public class SimulationPanel extends JPanel {
    /** The equations and the three latest series. */
    private final MultispeciesModel model = new MultispeciesModel();

    /** Creates the panel at its preferred 900×500 size and runs the model once. */
    public SimulationPanel() {
        setPreferredSize(new Dimension(900, 500));
        simulate();
    }

    /**
     * The model this panel draws; the window sets slider values on it and
     * hands its series to the phase plot.
     *
     * @return the model
     */
    public MultispeciesModel model() { return model; }

    /** Re-runs the model with its current parameters (does not repaint). */
    public void simulate() {
        model.simulate();
    }

    /**
     * Paints the grid, axes, legend and the three curves.  The y-axis runs
     * to 1.1 × the largest value any species reaches, so the plot rescales
     * when a parameter change lets a population climb.
     *
     * @param g the panel's graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        List<Double> C = model.carrots(), R = model.rabbits(), W = model.wolves();
        final double TMAX = MultispeciesModel.T_MAX;

        int width = getWidth(), height = getHeight();
        int left = 65, right = 20, top = 30, bottom = 50;
        int plotW = width - left - right;
        int plotH = height - top - bottom;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        // Dynamic y-axis: scale to the largest value across all three species.
        double maxY = 0;
        for (double v : C) maxY = Math.max(maxY, v);
        for (double v : R) maxY = Math.max(maxY, v);
        for (double v : W) maxY = Math.max(maxY, v);
        maxY = Math.max(maxY * 1.1, 0.1);

        // Grid lines and y-axis tick marks
        g2.setFont(g2.getFont().deriveFont(11f));
        for (int i = 0; i <= 4; i++) {
            double val = i * maxY / 4.0;
            int ty = mapY(val, 0, maxY, top, plotH);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, ty, left + plotW, ty);
            g2.setColor(Color.BLACK);
            g2.drawLine(left - 4, ty, left, ty);
            g2.drawString(String.format("%.2f", val), left - 42, ty + 4);
        }

        // X-axis tick marks (time)
        for (int i = 0; i <= 5; i++) {
            double t = i * TMAX / 5.0;
            int tx = mapX(t, 0, TMAX, left, plotW);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(tx, top, tx, top + plotH);
            g2.setColor(Color.BLACK);
            g2.drawLine(tx, top + plotH, tx, top + plotH + 4);
            g2.drawString(String.format("%.0f", t), tx - 8, top + plotH + 18);
        }

        // Axes
        g2.setColor(Color.BLACK);
        g2.drawLine(left, top + plotH, left + plotW, top + plotH);
        g2.drawLine(left, top, left, top + plotH);

        // Axis labels
        g2.drawString("Time (t)", left + plotW / 2 - 20, height - 8);
        Graphics2D g2r = (Graphics2D) g2.create();
        g2r.rotate(-Math.PI / 2, 14, top + plotH / 2);
        g2r.drawString("Population", 14 - 35, top + plotH / 2 + 4);
        g2r.dispose();

        // Legend
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 12f));
        g2.setColor(Color.GREEN.darker()); g2.drawString("Carrots", left + plotW - 120, top + 15);
        g2.setColor(Color.BLUE);           g2.drawString("Rabbits", left + plotW -  70, top + 15);
        g2.setColor(Color.RED);            g2.drawString("Wolves",  left + plotW -  10, top + 15);

        // Species curves
        drawCurve(g2, C, left, top, plotW, plotH, maxY, Color.GREEN.darker());
        drawCurve(g2, R, left, top, plotW, plotH, maxY, Color.BLUE);
        drawCurve(g2, W, left, top, plotW, plotH, maxY, Color.RED);
    }

    private void drawCurve(Graphics2D g2, List<Double> data,
                           int left, int top, int plotW, int plotH,
                           double maxY, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.8f));
        for (int i = 1; i < data.size(); i++) {
            int x1 = mapX(i - 1, 0, data.size() - 1, left, plotW);
            int y1 = mapY(data.get(i - 1), 0, maxY, top, plotH);
            int x2 = mapX(i,     0, data.size() - 1, left, plotW);
            int y2 = mapY(data.get(i),     0, maxY, top, plotH);
            g2.drawLine(x1, y1, x2, y2);
        }
    }

    private int mapX(double v, double srcMin, double srcMax, int left, int plotW) {
        return (int) (left + (v - srcMin) * plotW / (srcMax - srcMin));
    }

    private int mapY(double v, double srcMin, double srcMax, int top, int plotH) {
        return (int) (top + plotH - (v - srcMin) * plotH / (srcMax - srcMin));
    }
}
