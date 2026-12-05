
package ecosystem;

import java.util.Random;

/*
 * Lab 11 - DNA Genome Design
 *
 * DNA contains five digits (0-9).
 *
 * Position 0: Speed
 * 0-2 = 1 move, 3-7 = 2 moves, 8-9 = 3 moves.
 *
 * Position 1: Diet
 * 0-4 = prefers plants, 5-9 = prefers meat.
 *
 * Positions 2-3: Reproduction threshold
 * Two digits representing the energy threshold (00-99).
 *
 * Position 4: Metabolism
 * Higher digits increase energy consumption.
 * Faster movement also increases energy consumption.
 */

public abstract class Creature implements TurnTaker {

    protected String name;
    protected int row;
    protected int col;
    protected int energy;
    protected int age = 0;

    private String dna;

    private static final Random rng = new Random();

    public Creature(String name, int row, int col, int energy) {
        this(name, row, col, energy, randomDna(rng));
    }

    public Creature(String name, int row, int col,
                    int energy, String dna) {
        this.name = name;
        this.row = row;
        this.col = col;
        this.energy = energy;
        setDna(dna);
    }

    public String getDna() {
        return dna;
    }

    public void setDna(String dna) {
        if (dna == null || !dna.matches("[0-9]{5}")) {
            throw new IllegalArgumentException("Invalid DNA");
        }
        this.dna = dna;
    }

    public int speed() {
        return Character.getNumericValue(dna.charAt(0));
    }

    public int movementSteps() {
        if (speed() <= 2) return 1;
        if (speed() <= 7) return 2;
        return 3;
    }

    public int dietPreference() {
        return Character.getNumericValue(dna.charAt(1));
    }

    public int reproductionThreshold() {
        return Integer.parseInt(dna.substring(2, 4));
    }

    public int metabolism() {
        return Character.getNumericValue(dna.charAt(4));
    }

    public int energyCost() {
        return 1 + metabolism() / 3 + speed() / 3;
    }

    public static String randomDna(Random rng) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < 5; i++) {
            result.append(rng.nextInt(10));
        }

        return result.toString();
    }

    public static String mutate(String dna, double rate,
                                Random rng) {
        StringBuilder result = new StringBuilder(dna);

        for (int i = 0; i < dna.length(); i++) {
            if (rng.nextDouble() < rate) {
                result.setCharAt(i,
                    (char) ('0' + rng.nextInt(10)));
            }
        }

        return result.toString();
    }

    public String getName() { return name; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getEnergy() { return energy; }
    public int getAge() { return age; }

    public void setRow(int r) { row = r; }
    public void setCol(int c) { col = c; }
    public void addEnergy(int e) { energy += e; }

    public void increaseAge() {
        age++;
    }

    public boolean isAlive() {
        return energy > 0 && age < 150;
    }

protected void eat(World world) {

    Creature plant = null;
    Creature prey = null;

    for (int r = row - 1; r <= row + 1; r++) {
        for (int c = col - 1; c <= col + 1; c++) {

            if (!world.inBounds(r, c)) continue;

            for (Creature other :
                    world.getTile(r, c).getCreatures()) {

                if (other == this || !other.isAlive()) continue;

                if (other instanceof Plant) {
                    plant = other;
                } else if (other.getClass() != getClass()
                        && other.getEnergy() < energy) {
                    prey = other;
                }
            }
        }
    }

    Creature food;

    if (dietPreference() <= 4) {
        food = plant != null ? plant : prey;
    } else {
        food = prey != null ? prey : plant;
    }

    if (food != null) {
        energy += food instanceof Plant ? 12 : 18;

        world.getTile(food.getRow(), food.getCol())
                .removeCreature(food);

        world.getCreatures().remove(food);
    }
}



public void reproduce(World world) {

    if (!isAlive() || energy < reproductionThreshold()
            || energy < 10) {
        return;
    }

    Tile tile = world.getTile(row, col);

    if (tile.getCreatures().size() >= 4) {
        return;
    }

    int childEnergy = energy / 2;

    String childDna = mutate(getDna(), 0.05, rng);
    String childName = name + "_child";

    Creature child;

    if (this instanceof Bird) {
        child = new Bird(childName, row, col);
    } else if (this instanceof Fish) {
        child = new Fish(childName, row, col);
    } else if (this instanceof Mammal) {
        child = new Mammal(childName, row, col);
    } else if (this instanceof Tree) {
        child = new Tree(childName, row, col, childEnergy);
    } else if (this instanceof Flower) {
        child = new Flower(childName, row, col, childEnergy);
    } else if (this instanceof Moss) {
        child = new Moss(childName, row, col, childEnergy);
    } else {
        return;
    }

    child.setDna(childDna);
    child.energy = childEnergy;

    energy -= childEnergy;

    world.addCreature(child, row, col);
}

    
    public abstract String describe();

    public abstract char symbol();
}
