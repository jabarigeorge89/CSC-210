package com.example.carrotrabbit.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * The world the simulation runs in: a {@code width × height} field of carrots
 * and rabbits, plus the rules that move it forward one tick.  There is no
 * Swing here; the GUI paints whatever this class holds and its timer calls
 * {@link #update(int)} twenty times a second.
 *
 * <p>The rules, applied in this order on every tick:
 * <ol>
 *   <li>Every {@code carrotRefillInterval} ticks, throw away whatever carrots
 *       are left and scatter {@code carrotMax} new ones at random.</li>
 *   <li>Each rabbit moves and ages; a rabbit past its lifespan is removed.</li>
 *   <li>A rabbit touching a carrot eats it (the first one it finds) and has
 *       {@code rabbitFecundity × (1 − population / rabbitCarryingCapacity)}
 *       offspring, truncated to a whole number.  That factor is the logistic
 *       brake: it shrinks as the population nears the carrying capacity and
 *       goes negative above it, which is how the ceiling is enforced.</li>
 * </ol>
 *
 * <p>Every random choice is drawn from the {@link Random} given to the
 * constructor, so two ecosystems built with the same seed replay the same run.
 */
public class Ecosystem {

    /**
     * The population at which the logistic factor reaches zero and rabbits
     * stop having offspring.  Named as in the lab handout (step 13 asks you
     * to raise it and comment out the factor that uses it).
     */
    final int rabbitCarryingCapacity = 50;

    /** The most offspring one meal can produce, when the population is near zero. */
    final int rabbitFecundity = 3;

    private final int width, height;
    private final List<Carrot> carrots = new ArrayList<>();
    private final List<Rabbit> rabbits = new ArrayList<>();
    private final Random rand;

    private final int carrotMax;
    private final int carrotRefillInterval;

    /**
     * Creates a world with the rabbits scattered at random and the first crop
     * of carrots already in place.
     *
     * @param width                the field's width in pixels
     * @param height               the field's height in pixels
     * @param initRabbits          how many rabbits to start with
     * @param carrotMax            how many carrots each refill scatters
     * @param carrotRefillInterval ticks between refills; the refill happens when
     *                             {@code tick % carrotRefillInterval == 0}
     * @param rand                 the source of every random choice; pass a
     *                             seeded {@code Random} for a reproducible run
     */
    public Ecosystem(int width, int height, int initRabbits,
                     int carrotMax, int carrotRefillInterval, Random rand) {
        this.width = width;
        this.height = height;
        this.rand = rand;
        this.carrotMax = carrotMax;
        this.carrotRefillInterval = carrotRefillInterval;
        for (int i = 0; i < initRabbits; i++) {
            rabbits.add(new Rabbit(rand.nextInt(width), rand.nextInt(height), rand));
        }
        refillCarrots();
    }

    /**
     * Advances the world by one tick, applying the rules listed in the class
     * description.  The GUI timer calls this with a tick counter that starts
     * at 1; a test can call it in a loop with no window at all.
     *
     * @param tick the current tick number, used only to time the carrot refills
     */
    public void update(int tick) {
        if (tick % carrotRefillInterval == 0) refillCarrots();

        List<Rabbit> newRabbits = new ArrayList<>();

        Iterator<Rabbit> rit = rabbits.iterator();
        while (rit.hasNext()) {
            Rabbit r = rit.next();
            r.move(width, height);
            r.ageOneTick();
            if (r.isPastLifespan()) { rit.remove(); continue; }

            Iterator<Carrot> cit = carrots.iterator();
            while (cit.hasNext()) {
                Carrot c = cit.next();
                if (r.intersects(c)) {
                    cit.remove();
                    // logisticFactor goes negative when population exceeds
                    // rabbitCarryingCapacity, making offspring = 0 — this is
                    // exactly how the carrying-capacity ceiling is enforced here.
                    double logisticFactor = 1 - ((double) rabbits.size() / rabbitCarryingCapacity);
                    int offspring = (int) (rabbitFecundity * logisticFactor);
                    for (int j = 0; j < offspring; j++) newRabbits.add(new Rabbit(r.getX(), r.getY(), rand));
                    break;
                }
            }
        }
        rabbits.addAll(newRabbits);
    }

    private void refillCarrots() {
        carrots.clear();
        for (int i = 0; i < carrotMax; i++) {
            carrots.add(new Carrot(rand.nextInt(width - 10), rand.nextInt(height - 10)));
        }
    }

    /** The number the graph plots every tick.
     *  @return how many rabbits are alive right now */
    public int getRabbitCount() { return rabbits.size(); }

    /** Falls as rabbits eat and jumps back to the maximum on each refill.
     *  @return how many carrots are lying in the field right now */
    public int getCarrotCount() { return carrots.size(); }

    /** The carrots to paint; the list cannot be changed through this view.
     *  @return a read-only view of the live carrots */
    public List<Carrot> getCarrots() { return Collections.unmodifiableList(carrots); }

    /** The rabbits to paint; the list cannot be changed through this view.
     *  @return a read-only view of the live rabbits */
    public List<Rabbit> getRabbits() { return Collections.unmodifiableList(rabbits); }

    /** The right wall the rabbits bounce off.
     *  @return the field's width in pixels */
    public int getWidth() { return width; }

    /** The bottom wall the rabbits bounce off.
     *  @return the field's height in pixels */
    public int getHeight() { return height; }
}
