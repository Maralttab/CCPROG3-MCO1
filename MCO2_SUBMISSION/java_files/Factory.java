import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * A factory that produces some kinds of candy in a grid of slots from which the player picks candy.
 */
public class Factory extends Building {
    /** The largest possible production grid (width and height). */
    public static final int MAX_SIZE = 10;

    /** The possible outcomes of picking up a candy from a slot. */
    public enum PickResult { SUCCESS, VACANT, INVENTORY_FULL, INVALID_TILE }

    private final Candy[][] grid = new Candy[MAX_SIZE][MAX_SIZE];
    private final List<Candy> produced;
    private final Random random;
    private int activeSize;

    /**
     * Creates a factory. Its slots start vacant until {@link #refresh()} is called.
     *
     * <p><b>Pre-condition:</b> at least one candy is given.<br>
     * <b>Post-condition:</b> a factory with a 0-star-sized, vacant grid exists.</p>
     *
     * @param name     the name of the factory
     * @param x        the x-coordinate relative to home
     * @param y        the y-coordinate relative to home
     * @param random   the random generator used to stock the grid
     * @param produced the candies (type and flavor) this factory can generate
     */
    public Factory(String name, int x, int y, Random random, List<Candy> produced) {
        super(name, x, y);
        this.random = random;
        this.produced = new ArrayList<>(produced);
        this.activeSize = Rank.ZERO_STAR.getProductionSize();
    }

    /** @return a read-only list of the candies this factory can generate */
    public List<Candy> getProducedCandies() {
        return Collections.unmodifiableList(produced);
    }

    /**
     * Checks whether this factory can generate a candy.
     *
     * @param candy the candy (type and flavor)
     * @return true if the factory can generate it
     */
    public boolean produces(Candy candy) {
        return produced.contains(candy);
    }

    /** @return the current width/height of the usable grid */
    public int getActiveSize() {
        return activeSize;
    }

    /**
     * Fills every usable slot with a random candy this factory produces, replacing leftovers.
     *
     * <p><b>Post-condition:</b> no usable slot is vacant.</p>
     */
    public void refresh() {
        for (int r = 0; r < activeSize; r++) {
            for (int c = 0; c < activeSize; c++) {
                // Every usable slot gets a random candy from this factory's list
                grid[r][c] = produced.get(random.nextInt(produced.size()));
            }
        }
    }

    /**
     * Enlarges the usable grid. New slots stay vacant until the next refresh.
     *
     * <p><b>Pre-condition:</b> newSize does not exceed {@link #MAX_SIZE}.<br>
     * <b>Post-condition:</b> activeSize equals newSize if it was larger than before.</p>
     *
     * @param newSize the new width/height
     */
    public void expandTo(int newSize) {
        if (newSize > activeSize && newSize <= MAX_SIZE) {
            activeSize = newSize;
        }
    }

    /**
     * Gets the candy in a slot.
     *
     * @param row the 1-based row
     * @param col the 1-based column
     * @return the candy, or null if the slot is vacant or outside the usable grid
     */
    public Candy getCandyAt(int row, int col) {
        if (row < 1 || col < 1 || row > activeSize || col > activeSize) {
            return null;
        }
        return grid[row - 1][col - 1];
    }

    /**
     * Moves a candy from a slot into the inventory.
     *
     * <p><b>Post-condition:</b> on SUCCESS the slot becomes vacant and the inventory holds the candy;
     * otherwise nothing changes.</p>
     *
     * @param row       the 1-based row
     * @param col       the 1-based column
     * @param inventory the inventory receiving the candy
     * @return the outcome of the pick-up attempt
     */
    public PickResult pickUp(int row, int col, Inventory inventory) {
        if (row < 1 || col < 1 || row > activeSize || col > activeSize) {
            return PickResult.INVALID_TILE;
        }
        // Checks in order: invalid tile, vacant slot, then a full inventory
        Candy candy = grid[row - 1][col - 1];
        if (candy == null) {
            return PickResult.VACANT;
        }
        if (!inventory.add(candy)) {
            return PickResult.INVENTORY_FULL;
        }
        grid[row - 1][col - 1] = null;
        return PickResult.SUCCESS;
    }

    /**
     * Lets a visitor handle this factory.
     *
     * @param visitor the visitor that handles the building
     */
    @Override
    public void accept(BuildingVisitor visitor) {
        visitor.visit(this);
    }
}
