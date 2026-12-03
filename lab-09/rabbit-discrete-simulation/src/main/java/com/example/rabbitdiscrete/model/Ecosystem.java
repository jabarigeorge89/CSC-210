package com.example.rabbitdiscrete.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * The discrete rabbit model: a population that changes in whole generations.
 * Every call to {@link #simulateGeneration()} does, in order:
 * <ol>
 *   <li>make a fresh {@link CarrotSupply} of {@code carrotSupplyPerGen} carrots;</li>
 *   <li>shuffle the rabbits and let each forage once (first come, first served);</li>
 *   <li>charge every rabbit its metabolism and remove the ones with no energy left;</li>
 *   <li>shuffle again, pair the survivors off (0 with 1, 2 with 3, …) and add
 *       the offspring of every pair in which both were willing.</li>
 * </ol>
 * There is no Swing here; the window calls {@code simulateGeneration()} from
 * its timer and plots {@link #getPopulation()}.
 *
 * <p>The two shuffles are the model's only randomness.  They draw from the
 * {@link Random} given to the constructor, so two ecosystems built with the
 * same seed produce the same population sequence; the GUI uses the two-argument
 * constructor, which seeds from the clock.
 */
public class Ecosystem {
    private final ArrayList<Rabbit> rabbits;
    private final int carrotSupplyPerGen;
    private final Random rand;

    /**
     * Creates a population of newborn rabbits with a clock-seeded
     * {@code new Random()}, so every run is different — this is what the GUI uses.
     *
     * @param initialPopulation  how many rabbits to start with
     * @param carrotSupplyPerGen how many carrots are available each generation
     */
    public Ecosystem(int initialPopulation, int carrotSupplyPerGen) {
        this(initialPopulation, carrotSupplyPerGen, new Random());
    }

    /**
     * Creates a population of newborn rabbits whose shuffles draw from the
     * given {@link Random}; pass a seeded one for a reproducible run.
     *
     * @param initialPopulation  how many rabbits to start with
     * @param carrotSupplyPerGen how many carrots are available each generation
     * @param rand               the source of the two shuffles per generation
     */
    public Ecosystem(int initialPopulation, int carrotSupplyPerGen, Random rand) {
        this.carrotSupplyPerGen = carrotSupplyPerGen;
        this.rand = rand;
        rabbits = new ArrayList<>();
        for (int i = 0; i < initialPopulation; i++) rabbits.add(new Rabbit());
    }

    /** The number the graph plots after every generation.
     *  @return how many rabbits are alive right now */
    public int getPopulation() { return rabbits.size(); }

    /**
     * Advances the population by one generation, applying the four steps
     * listed in the class description.
     */
    public void simulateGeneration() {
        CarrotSupply supply = new CarrotSupply(carrotSupplyPerGen);
        Collections.shuffle(rabbits, rand);
        for (Rabbit r : rabbits) r.forage(supply);
        for (Rabbit r : rabbits) r.metabolize();
        rabbits.removeIf(r -> !r.isAlive());

        ArrayList<Rabbit> offspring = new ArrayList<>();
        Collections.shuffle(rabbits, rand);
        for (int i = 0; i < rabbits.size() - 1; i += 2) {
            Rabbit child = rabbits.get(i).mateWith(rabbits.get(i + 1));
            if (child != null) offspring.add(child);
        }
        rabbits.addAll(offspring);
    }
}
