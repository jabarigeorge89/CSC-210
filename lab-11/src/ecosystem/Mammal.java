
package ecosystem;

public class Mammal extends Creature {

    public Mammal(String name, int row, int col) {
        super(name, row, col, 25);
    }

    @Override
    public void takeTurn(World world) {

        energy -= energyCost();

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
        return "Mammal: " + name
                + " | Energy: " + energy
                + " | DNA: " + getDna();
    }

    @Override
    public char symbol() {
        return 'M';
    }
}
