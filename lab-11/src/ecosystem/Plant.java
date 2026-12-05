
package ecosystem;

public abstract class Plant extends Creature {

    public Plant(String name, int row, int col, int energy) {
        super(name, row, col, energy);
    }

    @Override
    public void takeTurn(World world) {
        energy = energy + 1;
        grow(world);
    }

    protected abstract void grow(World world);
}
