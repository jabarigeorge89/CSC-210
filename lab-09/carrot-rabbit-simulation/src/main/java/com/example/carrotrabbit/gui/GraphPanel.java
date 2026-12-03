package com.example.carrotrabbit.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * A population-over-time line graph for one species.  The y-axis ratchets up
 * to the largest population seen so the curve never clips, and the x-axis is
 * always stretched to the latest tick, so the whole run so far is visible.
 * Only the most recent {@value #MAX_DATA_POINTS} points are kept.
 *
 * <p>Note for lab 09 step 13: the local variable {@code maxPop} in
 * {@link #paintComponent} is axis scaling only; it has nothing to do with the
 * model's {@code rabbitCarryingCapacity}.
 */
class GraphPanel extends JPanel {
    private final String species;
    private final List<Integer> timeData = new ArrayList<>();
    private final List<Integer> popData  = new ArrayList<>();
    private int maxPopSeen = 1;
    // Cap the rolling window so the graph stays readable over long runs
    // and memory use stays bounded.
    private static final int MAX_DATA_POINTS = 2000;

    /**
     * Creates an empty graph titled "{@code species} Population".
     *
     * @param species the species name; "Rabbits" draws in red, anything else in blue
     */
    GraphPanel(String species) {
        this.species = species;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder(species + " Population"));
    }

    /**
     * Appends one data point, dropping the oldest once the window is full.
     *
     * @param t   the tick number
     * @param pop the population at that tick
     */
    void updateData(int t, int pop) {
        timeData.add(t);
        popData.add(pop);
        if (pop > maxPopSeen) maxPopSeen = pop;
        if (timeData.size() > MAX_DATA_POINTS) {
            timeData.remove(0);
            popData.remove(0);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        int w = getWidth(), h = getHeight();
        int left = 40, right = 10, top = 10, bottom = 30;
        int plotW = w - left - right;
        int plotH = h - top - bottom;

        // Grid lines and y-axis tick marks
        int maxPop = Math.max(maxPopSeen, 1);
        g2.setFont(g2.getFont().deriveFont(10f));
        for (int i = 0; i <= 4; i++) {
            int val = i * maxPop / 4;
            int ty  = top + plotH - (int)((double) val / maxPop * plotH);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(left, ty, left + plotW, ty);
            g2.setColor(Color.BLACK);
            g2.drawLine(left - 3, ty, left, ty);
            g2.drawString(String.valueOf(val), 2, ty + 3);
        }

        // Axes
        g2.setColor(Color.BLACK);
        g2.drawLine(left, top + plotH, left + plotW, top + plotH);
        g2.drawLine(left, top, left, top + plotH);

        if (timeData.size() < 2) return;

        int n = timeData.size();
        int maxTime = timeData.get(n - 1);
        g2.setColor(species.equals("Rabbits") ? Color.RED : Color.BLUE);
        for (int i = 1; i < n; i++) {
            int x1 = left + (int)((double) timeData.get(i - 1) / maxTime * plotW);
            int y1 = top + plotH - (int)((double) popData.get(i - 1) / maxPop * plotH);
            int x2 = left + (int)((double) timeData.get(i) / maxTime * plotW);
            int y2 = top + plotH - (int)((double) popData.get(i) / maxPop * plotH);
            g2.drawLine(x1, y1, x2, y2);
        }
    }
}
