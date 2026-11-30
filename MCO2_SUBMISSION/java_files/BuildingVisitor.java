/**
 * Handles each kind of {@link Building}. Used with {@link Building#accept(BuildingVisitor)} so that
 * the right behavior is chosen by the building itself (polymorphism) instead of by type checks.
 */
public interface BuildingVisitor {

    /**
     * Handles a factory.
     *
     * @param factory the factory being visited
     */
    void visit(Factory factory);

    /**
     * Handles a house.
     *
     * @param house the house being visited
     */
    void visit(House house);

    /**
     * Handles the player's home.
     *
     * @param home the home being visited
     */
    void visit(PlayerHome home);
}
