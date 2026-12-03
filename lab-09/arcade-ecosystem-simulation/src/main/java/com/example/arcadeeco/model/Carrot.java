package com.example.arcadeeco.model;

/**
 * A carrot lying in the world: a 10-pixel square that never moves.  Carrots
 * are the rabbits' only food, so how many there are and how often
 * {@link Ecosystem} refills them sets the bottom of the food chain.
 */
public class Carrot {
    private final int x, y;
    private final int size = 10;

    /**
     * Places a carrot with its top-left corner at the given pixel position.
     *
     * @param x horizontal position of the top-left corner, in pixels
     * @param y vertical position of the top-left corner, in pixels
     */
    public Carrot(int x, int y) { this.x = x; this.y = y; }

    /** Horizontal position of the square.
     *  @return the x-coordinate of the carrot's top-left corner, in pixels */
    public int getX() { return x; }

    /** Vertical position of the square.
     *  @return the y-coordinate of the carrot's top-left corner, in pixels */
    public int getY() { return y; }

    /** How big the carrot is drawn, and how big a target it makes.
     *  @return the side of the square the carrot occupies, in pixels (always 10) */
    public int getSize() { return size; }
}
