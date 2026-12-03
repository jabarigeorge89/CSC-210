package com.example.arcadeeco.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * The world the simulation runs in: a {@code width × height} field of
 * carrots, rabbits and wolves, plus the rules that move it forward one tick.
 * There is no Swing here; the GUI paints whatever this class holds and its
 * timer calls {@link #update(int)} twenty times a second.
 *
 * <p>The rules, applied in this order on every tick:
 * <ol>
 *   <li>Every {@code carrotRefillInterval} ticks, throw away whatever carrots
 *       are left and scatter {@code carrotMax} new ones at random.</li>
 *   <li>Each rabbit moves and ages; a rabbit past its lifespan is removed.
 *       A rabbit touching a carrot eats it (the first one it finds) and has
 *       {@code rabbitFecundity × (1 − rabbits / rabbitCarryingCapacity)}
 *       offspring, truncated to a whole number.</li>
 *   <li>Each wolf moves and ages; a wolf past its lifespan is removed.  A
 *       wolf touching a rabbit marks it eaten (the first one it finds) and has
 *       {@code wolfFecundity × (1 − wolves / wolfCarryingCapacity)} offspring,
 *       truncated.  The eaten rabbits are removed once every wolf has moved.</li>
 * </ol>
 * Each logistic factor shrinks as that species nears its carrying capacity and
 * goes negative above it, which is how the ceilings are enforced.
 *
 * <p>Every random choice is drawn from the {@link Random} given to the
 * constructor, so two ecosystems built with the same seed replay the same run.
 */
public class Ecosystem {

    /** Rabbit population at which the rabbits' logistic factor reaches zero. */
    final int rabbitCarryingCapacity = 50;
    /** Wolf population at which the wolves' logistic factor reaches zero. */
    final int wolfCarryingCapacity   = 20;
    /** The most offspring one carrot can give a rabbit, when rabbits are scarce. */
    final int rabbitFecundity = 3;
    /** The most offspring one rabbit can give a wolf, when wolves are scarce. */
    final int wolfFecundity   = 2;

    private final int width, height;
    private final List<Carrot> carrots = new ArrayList<>();
    private final List<Rabbit> rabbits = new ArrayList<>();
    private final List<Wolf>   wolves  = new ArrayList<>();
    private final Random rand;

    private final int carrotMax;
    private final int carrotRefillInterval;

    /**
     * Creates a world with the animals scattered at random and the first crop
     * of carrots already in place.
     *
     * @param width                the field's width in pixels
     * @param height               the field's height in pixels
     * @param initRabbits          how many rabbits to start with
     * @param initWolves           how many wolves to start with
     * @param carrotMax            how many carrots each refill scatters
     * @param carrotRefillInterval ticks between refills; the refill happens when
     *                             {@code tick % carrotRefillInterval == 0}
     * @param rand                 the source of every random choice; pass a
     *                             seeded {@code Random} for a reproducible run
     */
    public Ecosystem(int width, int height, int initRabbits, int initWolves,
                     int carrotMax, int carrotRefillInterval, Random rand) {
        this.width = width;
        this.height = height;
        this.rand = rand;
        this.carrotMax = carrotMax;
        this.carrotRefillInterval = carrotRefillInterval;
        for (int i = 0; i < initRabbits; i++)
            rabbits.add(new Rabbit(rand.nextInt(width), rand.nextInt(height), rand));
        for (int i = 0; i < initWolves; i++)
            wolves.add(new Wolf(rand.nextInt(width), rand.nextInt(height), rand));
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
        List<Wolf>   newWolves  = new ArrayList<>();
        List<Rabbit> rabbitsToRemove = new ArrayList<>();

        // Update rabbits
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
                    double lf = 1 - ((double) rabbits.size() / rabbitCarryingCapacity);
                    int offspring = (int) (rabbitFecundity * lf);
                    for (int j = 0; j < offspring; j++) newRabbits.add(new Rabbit(r.getX(), r.getY(), rand));
                    break;
                }
            }
        }
        rabbits.addAll(newRabbits);

        // Update wolves
        Iterator<Wolf> wit = wolves.iterator();
        while (wit.hasNext()) {
            Wolf w = wit.next();
            w.move(width, height);
            w.ageOneTick();
            if (w.isPastLifespan()) { wit.remove(); continue; }
            for (Rabbit r : new ArrayList<>(rabbits)) {
                if (w.intersects(r)) {
                    rabbitsToRemove.add(r);
                    double lf = 1 - ((double) wolves.size() / wolfCarryingCapacity);
                    int offspring = (int) (wolfFecundity * lf);
                    for (int j = 0; j < offspring; j++) newWolves.add(new Wolf(w.getX(), w.getY(), rand));
                    break;
                }
            }
        }
        wolves.addAll(newWolves);
        rabbits.removeAll(rabbitsToRemove);
    }

    private void refillCarrots() {
        carrots.clear();
        for (int i = 0; i < carrotMax; i++)
            carrots.add(new Carrot(rand.nextInt(width - 10), rand.nextInt(height - 10)));
    }

    /** The number the rabbit graph plots every tick.
     *  @return how many rabbits are alive right now */
    public int getRabbitCount() { return rabbits.size(); }

    /** The number the wolf graph plots every tick.
     *  @return how many wolves are alive right now */
    public int getWolfCount()   { return wolves.size();  }

    /** Falls as rabbits eat and jumps back to the maximum on each refill.
     *  @return how many carrots are lying in the field right now */
    public int getCarrotCount() { return carrots.size(); }

    /** The carrots to paint; the list cannot be changed through this view.
     *  @return a read-only view of the live carrots */
    public List<Carrot> getCarrots() { return Collections.unmodifiableList(carrots); }

    /** The rabbits to paint; the list cannot be changed through this view.
     *  @return a read-only view of the live rabbits */
    public List<Rabbit> getRabbits() { return Collections.unmodifiableList(rabbits); }

    /** The wolves to paint; the list cannot be changed through this view.
     *  @return a read-only view of the live wolves */
    public List<Wolf> getWolves() { return Collections.unmodifiableList(wolves); }

    /** The right wall the animals bounce off.
     *  @return the field's width in pixels */
    public int getWidth() { return width; }

    /** The bottom wall the animals bounce off.
     *  @return the field's height in pixels */
    public int getHeight() { return height; }
}
