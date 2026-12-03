package com.example.arcadeeco.gui;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Random;

import javax.swing.JPanel;

import com.example.arcadeeco.model.Carrot;
import com.example.arcadeeco.model.Ecosystem;
import com.example.arcadeeco.model.Rabbit;
import com.example.arcadeeco.model.Wolf;

/**
 * The dark-green field.  This panel owns the {@link Ecosystem}, steps it when
 * the container's timer says so, and paints it: orange squares for carrots,
 * white discs for rabbits, dark-grey discs for wolves.  It is the only GUI
 * class that touches the model.
 */
class SimulationArea extends JPanel {
    private final Ecosystem ecosystem;

    /**
     * Creates the field and a fresh ecosystem of the same size, seeded from
     * the clock ({@code new Random()}) so every run is different.
     *
     * @param width                the field's width in pixels
     * @param height               the field's height in pixels
     * @param initRabbits          how many rabbits to scatter at the start
     * @param initWolves           how many wolves to scatter at the start
     * @param carrotMax            how many carrots each refill scatters
     * @param carrotRefillInterval ticks between carrot refills
     */
    SimulationArea(int width, int height, int initRabbits, int initWolves,
                   int carrotMax, int carrotRefillInterval) {
        setBackground(new Color(30, 100, 30));
        ecosystem = new Ecosystem(width, height, initRabbits, initWolves,
                carrotMax, carrotRefillInterval, new Random());
    }

    /**
     * Advances the ecosystem one tick; called by the container's timer.
     *
     * @param tick the current tick number
     */
    void updateSimulation(int tick) { ecosystem.update(tick); }

    /** Passed to the rabbit graph every tick.
     *  @return how many rabbits are alive right now */
    int getRabbitCount() { return ecosystem.getRabbitCount(); }

    /** Passed to the wolf graph every tick.
     *  @return how many wolves are alive right now */
    int getWolfCount()   { return ecosystem.getWolfCount();  }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.ORANGE);
        for (Carrot c : ecosystem.getCarrots()) g.fillRect(c.getX(), c.getY(), c.getSize(), c.getSize());
        g.setColor(Color.WHITE);
        for (Rabbit r : ecosystem.getRabbits()) g.fillOval((int) r.getX(), (int) r.getY(), r.getSize(), r.getSize());
        g.setColor(Color.DARK_GRAY);
        for (Wolf w : ecosystem.getWolves()) g.fillOval((int) w.getX(), (int) w.getY(), w.getSize(), w.getSize());
    }
}
