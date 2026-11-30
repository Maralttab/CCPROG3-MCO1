/**
 * The directions the player can move in. Diagonal moves unlock at 3-star.
 */
public enum Direction {
    UP("Up", 0, 1), DOWN("Down", 0, -1), LEFT("Left", -1, 0), RIGHT("Right", 1, 0),
    UP_LEFT("Up-Left", -1, 1), UP_RIGHT("Up-Right", 1, 1),
    DOWN_LEFT("Down-Left", -1, -1), DOWN_RIGHT("Down-Right", 1, -1);

    private final String label;
    private final int dx;
    private final int dy;

    /**
     * Creates a direction.
     *
     * @param label the readable name
     * @param dx    the change in x (right is positive)
     * @param dy    the change in y (up is positive)
     */
    Direction(String label, int dx, int dy) {
        this.label = label;
        this.dx = dx;
        this.dy = dy;
    }

    /** @return the change in x of one step */
    public int dx() {
        return dx;
    }

    /** @return the change in y of one step */
    public int dy() {
        return dy;
    }

    /** @return true if the direction moves along both axes */
    public boolean isDiagonal() {
        return dx != 0 && dy != 0;
    }

    /** @return the readable name, e.g. "Up-Left" */
    @Override
    public String toString() {
        return label;
    }
}
