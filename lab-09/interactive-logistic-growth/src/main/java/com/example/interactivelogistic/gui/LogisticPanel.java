package com.example.interactivelogistic.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;
import java.util.List;

import com.example.interactivelogistic.model.LogisticModel;

/**
 * The graph: population x against time t for the current r, K and x₀.
 *
 * <p>The panel owns a {@link LogisticModel}.  The window's sliders call
 * {@link #setR}, {@link #setK} and {@link #setX0}; each one updates the
 * model (which re-runs the simulation) and repaints.  Painting draws a light
 * grid, labelled axes that rescale to the tallest point of the curve (the
 * population starts above K when x₀ &gt; K), a dashed red line at K and the
 * blue population curve itself.
 */
@SuppressWarnings("serial")
public class LogisticPanel extends JPanel {
    /** The equation and its latest (t, x) samples. */
    private final LogisticModel model = new LogisticModel();

    /** Creates the panel at its preferred 800×500 size and runs the model once. */
    public LogisticPanel() {
        setPreferredSize(new Dimension(800, 500));
        model.simulate();
    }

    /**
     * Sets the growth rate, recomputes the curve and repaints.
     *
     * @param r the new growth rate
     */
    public void setR(double r)   { model.setR(r);   repaint(); }

    /**
     * Sets the carrying capacity, recomputes the curve and repaints.
     *
     * @param K the new carrying capacity, greater than zero
     */
    public void setK(double K)   { model.setK(K);   repaint(); }

    /**
     * Sets the starting population, recomputes the curve and repaints.
     *
     * @param x0 the new population at t = 0
     */
    public void setX0(double x0) { model.setX0(x0); repaint(); }

    /**
     * Paints the grid, axes, tick labels, the dashed K line and the curve.
     * The y-axis runs to 1.1 × the larger of K and the curve's maximum, so a
     * curve that starts above K is never clipped.
     *
     * @param g the panel's graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double r = model.r(), K = model.k(), x0 = model.x0();
        final double tMax = LogisticModel.T_MAX;
        List<Double> time = model.time();
        List<Double> population = model.population();

        int width = getWidth(), height = getHeight();
        int left = 65, right = 20, top = 35, bottom = 50;
        int plotW = width - left - right;
        int plotH = height - top - bottom;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        // Title showing current parameter values
        g2.setColor(Color.BLACK);
        g2.setFont(g2.getFont().deriveFont(12f));
        g2.drawString(String.format("r = %.2f   K = %.2f   x₀ = %.2f", r, K, x0),
                      left, top - 12);

        // Y-axis scale: accommodate population that may exceed K (e.g., x0 > K)
        double maxPop = population.isEmpty() ? K
                : Math.max(K, Collections.max(population)) * 1.1;

        // Horizontal grid lines and y-axis tick labels
        g2.setFont(g2.getFont().deriveFont(11f));
        for (int i = 0; i <= 5; i++) {
            double val = i * maxPop / 5.0;
            int ty = mapY(val, 0, maxPop, top, plotH);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, ty, left + plotW, ty);
            g2.setColor(Color.BLACK);
            g2.drawLine(left - 4, ty, left, ty);
            g2.drawString(String.format("%.2f", val), left - 42, ty + 4);
        }

        // X-axis tick marks and time labels
        for (int i = 0; i <= 5; i++) {
            double t = i * tMax / 5.0;
            int tx = mapX(t, 0, tMax, left, plotW);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(tx, top, tx, top + plotH);
            g2.setColor(Color.BLACK);
            g2.drawLine(tx, top + plotH, tx, top + plotH + 4);
            g2.drawString(String.format("%.0f", t), tx - 8, top + plotH + 18);
        }

        // Axes
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawLine(left, top + plotH, left + plotW, top + plotH); // x-axis
        g2.drawLine(left, top, left, top + plotH);                  // y-axis

        // Axis labels
        g2.drawString("Time (t)", left + plotW / 2 - 20, height - 8);
        Graphics2D g2r = (Graphics2D) g2.create();
        g2r.rotate(-Math.PI / 2, 14, top + plotH / 2);
        g2r.drawString("Population (x)", 14 - 45, top + plotH / 2 + 4);
        g2r.dispose();

        if (population.isEmpty()) return;

        // K equilibrium line (dashed red)
        if (K <= maxPop) {
            int eqY = mapY(K, 0, maxPop, top, plotH);
            g2.setColor(Color.RED);
            g2.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                    0, new float[]{6, 4}, 0));
            g2.drawLine(left, eqY, left + plotW, eqY);
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawString(String.format("K = %.2f", K), left + 5, eqY - 5);
        }

        // Population curve
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(1.8f));
        int n = population.size();
        for (int i = 1; i < n; i++) {
            int x1 = mapX(time.get(i - 1), 0, tMax, left, plotW);
            int y1 = mapY(population.get(i - 1), 0, maxPop, top, plotH);
            int x2 = mapX(time.get(i), 0, tMax, left, plotW);
            int y2 = mapY(population.get(i), 0, maxPop, top, plotH);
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
