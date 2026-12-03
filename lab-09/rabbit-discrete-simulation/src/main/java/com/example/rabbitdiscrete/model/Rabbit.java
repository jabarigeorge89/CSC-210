package com.example.rabbitdiscrete.model;

/**
 * One rabbit in the discrete model, reduced to a single number: its energy.
 * A rabbit is born with 1.0, gains 1.0 for every carrot it forages, pays 0.5
 * per generation to stay alive, dies when its energy reaches zero, and is
 * willing to mate once it has 2.0 or more.  Mating costs each parent 1.0 and
 * produces one newborn, so energy is conserved apart from the metabolism tax —
 * which is what ties the population to the carrot supply.
 */
public class Rabbit {
    private double energy;

    /** Creates a newborn with 1.0 unit of energy: alive, but two meals short of breeding. */
    public Rabbit() {
        this.energy = 1.0;
    }

    /**
     * Tries to take one carrot from the supply; a carrot is worth 1.0 energy.
     * If the supply is empty nothing happens.
     *
     * @param supply this generation's carrots
     */
    public void forage(CarrotSupply supply) {
        if (supply.takeCarrot()) energy += 1.0;
    }

    /** Charges the per-generation cost of living, 0.5 energy. */
    public void metabolize() { energy -= 0.5; }

    /** Whether the rabbit survives into the next generation.
     *  @return true while energy is above zero */
    public boolean isAlive()        { return energy > 0; }

    /** Whether the rabbit has enough in reserve to pay for a litter.
     *  @return true once energy is 2.0 or more */
    public boolean isWillingToMate(){ return energy >= 2.0; }

    /**
     * Breeds with a partner if both are willing: each parent pays 1.0 energy
     * and a newborn is returned.  Otherwise nothing changes.
     *
     * @param partner the rabbit this one has been paired with
     * @return the newborn, or {@code null} if either parent was not willing
     */
    public Rabbit mateWith(Rabbit partner) {
        if (this.isWillingToMate() && partner.isWillingToMate()) {
            this.energy    -= 1.0;
            partner.energy -= 1.0;
            return new Rabbit();
        }
        return null;
    }

    /** The rabbit's one state variable, in carrots' worth.
     *  @return the current energy */
    public double getEnergy() { return energy; }
}
