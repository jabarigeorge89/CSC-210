package com.example.rabbitdiscrete.model;

/**
 * This generation's carrots: a countdown.  The ecosystem makes a fresh supply
 * every generation and the rabbits, in shuffled order, each try to take one;
 * once the count hits zero the rest go hungry.  That fixed budget is the only
 * thing in the model that limits the population.
 */
public class CarrotSupply {
    private int availableCarrots;

    /**
     * Creates a supply of the given size.
     *
     * @param count how many carrots can be taken this generation
     */
    public CarrotSupply(int count) { availableCarrots = count; }

    /**
     * Hands out one carrot if any are left.
     *
     * @return true if a carrot was taken, false if the supply was already empty
     */
    public boolean takeCarrot() {
        if (availableCarrots > 0) { availableCarrots--; return true; }
        return false;
    }

    /** How much of the budget is left.
     *  @return the number of carrots not yet taken */
    public int getAvailableCarrots() { return availableCarrots; }
}
