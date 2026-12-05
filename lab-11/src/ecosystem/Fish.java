
package ecosystem;

public class Fish extends Creature {

    public Fish(String name, int row, int col) {
        super(name, row, col, 15);
    }

    @Override
    public void takeTurn(World world) {

        energy -= energyCost();

        for (int i = 0; i < movementSteps() && isAlive(); i++) {

            int direction = (int)(Math.random() * 4);

            int newRow = row;
            int newCol = col;

            if (direction == 0) {
                newRow--;
            } else if (direction == 1) {
                newRow++;
            } else if (direction == 2) {
                newCol--;
            } else {
                newCol++;
            }

            if (world.inBounds(newRow, newCol)) {
                Tile tile = world.getTile(newRow, newCol);

                if (tile.isEmpty() && tile.getWater() > 0) {
                    world.moveCreature(this, newRow, newCol);
                }
            }
        }
    }

    @Override
    public String describe() {
        return "Fish: " + name
                + " | Energy: " + energy
                + " | DNA: " + getDna();
    }

    @Override
    public char symbol() {
        return 'F';
    }
}
