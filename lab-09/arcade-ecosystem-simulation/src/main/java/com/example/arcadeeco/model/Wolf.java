package com.example.arcadeeco.model;

import java.util.Random;

/**
 * One wolf: a 20-pixel sprite that wanders at 3 pixels per tick (faster than
 * a rabbit), bounces off the walls, ages one tick per update and dies after
 * 600 ticks.  A wolf can tell whether it is touching a rabbit; the eating,
 * breeding and dying rules are applied by {@link Ecosystem#update(int)}.
 * The movement code is the same as {@link Rabbit}'s with different numbers.
 *
 * <p>All of the wolf's randomness comes from the {@link Random} handed to the
 * constructor, so a seeded ecosystem replays the same run every time.
 */
public class Wolf {
    private double x, y;
    private final int size = 20;
    private int age = 0;
    private final int lifespan = 600;
    private double dx, dy;
    private final double speed = 3.0;
    private final Random rand;

    /**
     * Creates a wolf at a position, heading in a random direction at
     * {@code speed} pixels per tick.
     *
     * @param x    horizontal position of the top-left corner, in pixels
     * @param y    vertical position of the top-left corner, in pixels
     * @param rand the world's random source; one {@code nextDouble()} picks the heading
     */
    public Wolf(double x, double y, Random rand) {
        this.x = x; this.y = y;
        this.rand = rand;
        double angle = rand.nextDouble() * 2 * Math.PI;
        dx = speed * Math.cos(angle);
        dy = speed * Math.sin(angle);
    }

    /**
     * Moves one tick.  With probability 0.05 the heading first wobbles by up
     * to ±22.5° (the speed is unchanged); then the wolf advances by its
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

    /** Ages the wolf by one tick; the ecosystem calls this once per update. */
    void ageOneTick() { age++; }

    /** Whether old age has caught up with the wolf.
     *  @return true once it has lived longer than its 600-tick lifespan and must be removed */
    boolean isPastLifespan() { return age > lifespan; }

    /**
     * Tells whether this wolf's square overlaps a rabbit's.  Both positions
     * are truncated to whole pixels first, and squares that only share an
     * edge do not count — the same test {@code java.awt.Rectangle.intersects}
     * makes, written out so the model needs no AWT.
     *
     * @param r the rabbit to test against
     * @return true if the two squares overlap by at least one pixel
     */
    public boolean intersects(Rabbit r) {
        int wx = (int) x, wy = (int) y;
        int rx = (int) r.getX(), ry = (int) r.getY();
        return wx < rx + r.getSize() && wx + size > rx
            && wy < ry + r.getSize() && wy + size > ry;
    }

    /** Horizontal position, kept as a double so slow diagonal motion accumulates.
     *  @return the x-coordinate of the wolf's top-left corner, in pixels */
    public double getX() { return x; }

    /** Vertical position, kept as a double for the same reason.
     *  @return the y-coordinate of the wolf's top-left corner, in pixels */
    public double getY() { return y; }

    /** How big the wolf is drawn and how big a mouth it has.
     *  @return the side of the square the wolf occupies, in pixels (always 20) */
    public int getSize() { return size; }
}
