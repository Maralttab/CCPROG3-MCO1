/**
 * A building that stands on one tile of the world. Coordinates are relative to the player's home,
 * which is at (0, 0); x grows to the right and y grows upward.
 */
public abstract class Building {
    private final String name;
    private final int x;
    private final int y;

    /**
     * Creates a building.
     *
     * @param name the name of the building
     * @param x    the x-coordinate relative to the home tile
     * @param y    the y-coordinate relative to the home tile
     */
    public Building(String name, int x, int y) {
        this.name = name;
        this.x = x;
        this.y = y;
    }

    /** @return the name of the building */
    public String getName() {
        return name;
    }

    /** @return the x-coordinate relative to the home tile */
    public int getX() {
        return x;
    }

    /** @return the y-coordinate relative to the home tile */
    public int getY() {
        return y;
    }

    /**
     * Gets the star rank at which the tile of this building becomes accessible. The world grows one
     * ring of tiles per rank, starting from a 7x7 world at 0-star.
     *
     * @return the rank (in stars) that unlocks this building's tile
     */
    public int getUnlockStars() {
        return Math.max(0, Math.max(Math.abs(x), Math.abs(y)) - 3);
    }

    /**
     * Tells whether landing on this building should automatically start an interaction.
     *
     * @return true by default; subclasses may return false (e.g. a completed house)
     */
    public boolean promptsOnVisit() {
        return true;
    }

    /**
     * Lets a visitor handle this building. Each kind of building calls the visit method meant for it
     * (double dispatch), so the caller never needs to check what kind of building it is.
     *
     * @param visitor the visitor that handles the building
     */
    public abstract void accept(BuildingVisitor visitor);
}
