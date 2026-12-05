
package ecosystem;

public class Bird extends Creature {

    public Bird(String name, int row, int col) {
        super(name, row, col, 20);
    }

    @Override
    public void takeTurn(World world) {

        energy -= energyCost();
        if (!isAlive()) return;

eat(world);

        for (int i = 0; i < movementSteps() && isAlive(); i++) {

            int newRow = row + (int)(Math.random() * 3) - 1;
            int newCol = col + (int)(Math.random() * 3) - 1;

            if (world.inBounds(newRow, newCol)) {
                Tile tile = world.getTile(newRow, newCol);

                if (tile.isEmpty()) {
                    world.moveCreature(this, newRow, newCol);
                }
            }
        }
    }

    @Override
    public String describe() {
        return "Bird: " + name
                + " | Energy: " + energy
                + " | DNA: " + getDna();
    }

    @Override
    public char symbol() {
        return 'B';
    }
}
