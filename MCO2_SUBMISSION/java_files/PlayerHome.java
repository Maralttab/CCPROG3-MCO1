/**
 * The player's home at the center of the world, where the day can be ended.
 */
public class PlayerHome extends Building {

    /**
     * Creates the player's home at the center of the world.
     */
    public PlayerHome() {
        super("Your Home", 0, 0);
    }

    /**
     * Lets a visitor handle the home.
     *
     * @param visitor the visitor that handles the building
     */
    @Override
    public void accept(BuildingVisitor visitor) {
        visitor.visit(this);
    }
}
