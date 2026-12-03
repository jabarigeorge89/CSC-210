package com.example.rabbitdiscrete.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JPanel;

/**
 * The population-over-generations plot.  Point 0 is the starting population
 * and each later point is one generation; the x-axis is always stretched to
 * fit the whole run and the y-axis ratchets up to the largest population seen,
 * so the curve never shrinks or clips mid-run.  Axes, grid lines, tick labels
 * and axis titles are drawn by hand in {@link #paintComponent}.
 *
 * <p>The panel owns the history it draws: the window calls
 * {@link #addPoint(int)} after every generation, {@link #clear()} on Reset,
 * and {@link #getHistory()} when exporting a CSV.
 */
public class GraphPanel extends JPanel {

    /** Population after each generation; index 0 is the starting population. */
    private final List<Integer> populationHistory = new ArrayList<>();

    // Tracks the running maximum population so the y-axis never shrinks mid-run.
    /** Running maximum of the history, so the y-axis never shrinks mid-run. */
    private int graphMaxPop = 1;

    /** Creates an empty plot; the window sets its preferred size. */
    public GraphPanel() {}

    /**
     * Records one generation's population and repaints.
     *
     * @param pop the population after the generation just simulated
     */
    public void addPoint(int pop) {
        populationHistory.add(pop);
        if (pop > graphMaxPop) graphMaxPop = pop;
        repaint();
    }

    /** Forgets the whole run and resets the y-axis, ready for a new starting population. */
    public void clear() {
        graphMaxPop = 1;
        populationHistory.clear();
    }

    /** The numbers behind the plot, in generation order, for the CSV export.
     *  @return a read-only view of the population history */
    public List<Integer> getHistory() { return Collections.unmodifiableList(populationHistory); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth(), height = getHeight();
        int left = 65, right = 20, top = 30, bottom = 50;
        int plotW = width - left - right;
        int plotH = height - top - bottom;

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, width, height);

        int maxPop = Math.max(graphMaxPop, 1);

        // Horizontal grid lines and y-axis tick marks
        g2.setFont(g2.getFont().deriveFont(11f));
        for (int i = 0; i <= 4; i++) {
            int val = i * maxPop / 4;
            int ty  = top + plotH - (int)((double) val / maxPop * plotH);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, ty, left + plotW, ty);
            g2.setColor(Color.BLACK);
            g2.drawLine(left - 4, ty, left, ty);
            g2.drawString(String.valueOf(val), left - 38, ty + 4);
        }

        // X-axis tick marks — one every ~10 generations, or spaced to fit
        if (populationHistory.size() >= 2) {
            int numPoints = populationHistory.size();
            int tickEvery = Math.max(1, numPoints / 10);
            for (int i = 0; i < numPoints; i += tickEvery) {
                int tx = left + (int)((double) i / (numPoints - 1) * plotW);
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawLine(tx, top, tx, top + plotH);
                g2.setColor(Color.BLACK);
                g2.drawLine(tx, top + plotH, tx, top + plotH + 4);
                g2.drawString(String.valueOf(i), tx - 8, top + plotH + 18);
            }
        }

        // Axes
        g2.setColor(Color.BLACK);
        g2.drawLine(left, top + plotH, left + plotW, top + plotH); // x-axis
        g2.drawLine(left, top, left, top + plotH);                  // y-axis

        // Axis labels
        g2.drawString("Generation", left + plotW / 2 - 25, height - 10);

        Graphics2D g2r = (Graphics2D) g2.create();
        g2r.rotate(-Math.PI / 2, 14, top + plotH / 2);
        g2r.drawString("Population", 14 - 35, top + plotH / 2 + 4);
        g2r.dispose();

        if (populationHistory.size() < 2) return;

        int numPoints = populationHistory.size();
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(1.5f));
        for (int i = 1; i < numPoints; i++) {
            int x1 = left + (int)((double)(i - 1) / (numPoints - 1) * plotW);
            int y1 = top + plotH - (int)((double) populationHistory.get(i - 1) / maxPop * plotH);
            int x2 = left + (int)((double) i / (numPoints - 1) * plotW);
            int y2 = top + plotH - (int)((double) populationHistory.get(i) / maxPop * plotH);
            g2.drawLine(x1, y1, x2, y2);
        }
    }
}
