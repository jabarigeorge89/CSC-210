package com.example.arcadeeco.model;

import java.util.Random;

/**
 * One rabbit: a 15-pixel sprite that wanders at 2 pixels per tick, bounces
 * off the walls, ages one tick per update and dies after 500 ticks.  A rabbit
 * can tell whether it is touching a carrot; the eating, breeding and dying
 * rules — and being eaten by a {@link Wolf} — are applied by
 * {@link Ecosystem#update(int)}, not here.
 *
 * <p>All of the rabbit's randomness — its starting heading and the occasional
 * 5% wobble in {@link #move(int, int)} — comes from the {@link Random} handed
 * to the constructor, so a seeded ecosystem replays the same run every time.
 */
public class Rabbit {
    private double x, y;
    private final int size = 15;
    private int age = 0;
    private final int lifespan = 500;
    private double dx, dy;
    private final double speed = 2.0;
    private final Random rand;

    /**
     * Creates a rabbit at a position, heading in a random direction at
     * {@code speed} pixels per tick.
     *
     * @param x    horizontal position of the top-left corner, in pixels
     * @param y    vertical position of the top-left corner, in pixels
     * @param rand the world's random source; one {@code nextDouble()} picks the heading
     */
    public Rabbit(double x, double y, Random rand) {
        this.x = x; this.y = y;
        this.rand = rand;
        double angle = rand.nextDouble() * 2 * Math.PI;
        dx = speed * Math.cos(angle);
        dy = speed * Math.sin(angle);
    }

    /**
     * Moves one tick.  With probability 0.05 the heading first wobbles by up
     * to ±22.5° (the speed is unchanged); then the rabbit advances by its
     * velocity and reflects off any wall it would cross, staying inside
     * {@code [0, width − size] × [0, height − size]}.
     *
     * @param width  the world's width in pixels (the right wall)
     * @param height the world's height in pixels (the bottom wall)
     */
    public void move(int width, int height) {
        if (rand.nextDouble() < 0.05) {
            double perturb = (rand.nextDouble() - 0.5) * (Math.PI / 4);
            double spd = Math.sqrt(dx * dx + dy * dy);
            double angle = Math.atan2(dy, dx) + perturb;
            dx = spd * Math.cos(angle); dy = spd * Math.sin(angle);
        }
        x += dx; y += dy;
        if (x < 0) { x = 0; dx = -dx; }
        if (x > width  - size) { x = width  - size; dx = -dx; }
        if (y < 0) { y = 0; dy = -dy; }
        if (y > height - size) { y = height - size; dy = -dy; }
    }

    /** Ages the rabbit by one tick; the ecosystem calls this once per update. */
    void ageOneTick() { age++; }

    /** Whether old age has caught up with the rabbit.
     *  @return true once it has lived longer than its 500-tick lifespan and must be removed */
    boolean isPastLifespan() { return age > lifespan; }

    /**
     * Tells whether this rabbit's square overlaps a carrot's.  The position is
     * truncated to whole pixels first, and squares that only share an edge do
     * not count — the same test {@code java.awt.Rectangle.intersects} makes,
     * written out so the model needs no AWT.
     *
     * @param c the carrot to test against
     * @return true if the two squares overlap by at least one pixel
     */
    public boolean intersects(Carrot c) {
        int rx = (int) x, ry = (int) y;
        return rx < c.getX() + c.getSize() && rx + size > c.getX()
            && ry < c.getY() + c.getSize() && ry + size > c.getY();
    }

    /** Horizontal position, kept as a double so slow diagonal motion accumulates.
     *  @return the x-coordinate of the rabbit's top-left corner, in pixels */
    public double getX() { return x; }

    /** Vertical position, kept as a double for the same reason.
     *  @return the y-coordinate of the rabbit's top-left corner, in pixels */
    public double getY() { return y; }

    /** How big the rabbit is drawn, how big a mouth it has, and how big a meal it makes.
     *  @return the side of the square the rabbit occupies, in pixels (always 15) */
    public int getSize() { return size; }
}
