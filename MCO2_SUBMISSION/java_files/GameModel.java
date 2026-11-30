import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The model of Candy Courier: the world, the player and the day. It holds all game rules and has no
 * knowledge of any screen. Views register as {@link GameListener}s and are told when something changed.
 */
public class GameModel {
    private final World world;
    private final Player player;
    private final List<GameListener> listeners = new ArrayList<>();
    private int day = 1;
    private boolean gameOver;

    /**
     * Starts a new game: the world is populated and the factories are stocked for day 1.
     *
     * <p><b>Pre-condition:</b> playerName is not blank.<br>
     * <b>Post-condition:</b> a 0-star player stands at home on day 1.</p>
     *
     * @param playerName the player's name
     * @param random     the random generator used to stock the factories
     */
    public GameModel(String playerName, Random random) {
        // Build the world: place the home, factories and houses, then stock the factories for day 1
        this.world = new World();
        GameData.populate(world, random);
        world.applyRank(Rank.ZERO_STAR);
        world.refreshFactories();
        // The player starts at home with 0 XP and an empty inventory
        this.player = new Player(playerName.trim());
    }

    /** @return the world */
    public World getWorld() {
        return world;
    }

    /** @return the player */
    public Player getPlayer() {
        return player;
    }

    /** @return the current day number (starting at 1) */
    public int getDay() {
        return day;
    }

    /** @return true once the player became a 5-star courier and delivered every order */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Registers a view that wants to be told about changes.
     *
     * @param listener the listener to add
     */
    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    /**
     * Tells every listener that the model changed.
     */
    private void fireChanged() {
        for (GameListener l : new ArrayList<>(listeners)) {
            l.modelChanged();
        }
    }

    /**
     * Gets the building on the tile the player stands on.
     *
     * @return the building, or null if the tile is empty
     */
    public Building getBuildingHere() {
        return world.getBuildingAt(player.getX(), player.getY());
    }

    /**
     * Moves the player one tile. The world does not wrap around, and diagonal moves need 3-star.
     *
     * <p><b>Post-condition:</b> if the result is MOVED the player is on the new tile and has taken one step;
     * otherwise nothing changed.</p>
     *
     * @param direction the direction to move in
     * @return what happened, with the feedback text
     */
    public MoveResult move(Direction direction) {
        // Rule 1: diagonal moves are only allowed from 3-star
        if (direction.isDiagonal() && !player.getRank().isDiagonalAllowed()) {
            return new MoveResult(MoveResult.Status.DIAGONAL_LOCKED,
                    "Diagonal movement unlocks at 3-star.", null);
        }
        // Rule 2: work out the destination tile; the world does not wrap around, so a tile outside it is refused
        int newX = player.getX() + direction.dx();
        int newY = player.getY() + direction.dy();
        if (!world.isInBounds(newX, newY)) {
            return new MoveResult(MoveResult.Status.BLOCKED_BORDER, "You can't go " + direction
                    + ": that is beyond the edge of the world. You are still at "
                    + world.describeLocation(player.getX(), player.getY()) + ".", null);
        }
        // The move is valid: update the position, count one step and tell the views
        player.moveTo(newX, newY);
        fireChanged();
        return new MoveResult(MoveResult.Status.MOVED,
                "You moved " + direction + " to " + world.describeLocation(newX, newY) + ".",
                world.getBuildingAt(newX, newY));
    }

    /**
     * Picks up the candies in the chosen slots of a factory, in order, until the inventory is full.
     *
     * <p><b>Pre-condition:</b> the player is standing on the factory.<br>
     * <b>Post-condition:</b> picked candies are in the inventory and their slots are vacant.</p>
     *
     * @param factory the factory
     * @param tiles   the chosen slots as {row, column} pairs (both starting at 1)
     * @return a summary of what was picked up
     */
    public PickSummary pickUp(Factory factory, List<int[]> tiles) {
        // Go through the chosen slots in order and stop as soon as the inventory is full
        List<Candy> picked = new ArrayList<>();
        int vacant = 0;
        boolean full = false;
        for (int[] tile : tiles) {
            // Remember the candy first, because the slot becomes vacant after a successful pick-up
            Candy candy = factory.getCandyAt(tile[0], tile[1]);
            Factory.PickResult result = factory.pickUp(tile[0], tile[1], player.getInventory());
            if (result == Factory.PickResult.SUCCESS) {
                picked.add(candy);
            } else if (result == Factory.PickResult.VACANT) {
                vacant++;
            } else if (result == Factory.PickResult.INVENTORY_FULL) {
                full = true;
                break;
            }
        }
        fireChanged();
        return new PickSummary(picked, vacant, full);
    }

    /**
     * Ends the day: every accessible factory is restocked and the day number increases.
     *
     * <p><b>Post-condition:</b> day increased by 1 and no usable slot of an accessible factory is vacant.</p>
     *
     * @return the feedback text
     */
    public String endDay() {
        world.refreshFactories();
        // New day: every accessible factory was restocked above and the day counter goes up
        day++;
        fireChanged();
        return "You called it a day. All factories restocked with fresh candy. Day " + day + " begins!";
    }

    /**
     * Tries to deliver a house's order. On success the candies are removed, XP is earned and the
     * player may be promoted, which grows the world and opens factories.
     *
     * <p><b>Pre-condition:</b> the player is standing on the house.<br>
     * <b>Post-condition:</b> on DELIVERED the house is marked delivered and the XP is added.</p>
     *
     * @param house the house
     * @return what happened
     */
    public DeliveryResult deliver(House house) {
        // Remember the rank so that a promotion can be detected after the XP is added
        Rank before = player.getRank();
        if (house.isDelivered()) {
            return new DeliveryResult(DeliveryResult.Status.ALREADY_DELIVERED, 0, new ArrayList<>(),
                    before, before, new ArrayList<>(), false);
        }
        // Refuse the delivery if any ordered candy is missing
        List<String> shortages = house.getShortages(player);
        if (!shortages.isEmpty()) {
            return new DeliveryResult(DeliveryResult.Status.NOT_ENOUGH_CANDY, 0, shortages,
                    before, before, new ArrayList<>(), false);
        }
        // Enough candy: remove it, mark the house delivered and add the XP reward
        int xp = house.deliver(player);
        Rank now = player.getRank();
        List<Factory> opened = new ArrayList<>();
        // Promotion: grow the world and the factory grids, and collect the factories that just opened
        if (now != before) {
            world.applyRank(now);
            for (Factory f : world.getFactories()) {
                if (f.getUnlockStars() > before.getStars() && f.getUnlockStars() <= now.getStars()) {
                    opened.add(f);
                }
            }
        }
        // The game ends when the player is 5-star and every order has been delivered
        boolean completed = now == Rank.FIVE_STAR && world.allHousesDelivered();
        if (completed) {
            gameOver = true;
        }
        fireChanged();
        return new DeliveryResult(DeliveryResult.Status.DELIVERED, xp, new ArrayList<>(), before, now,
                opened, completed);
    }

    /**
     * Discards the candies in several inventory slots.
     *
     * @param slotNumbers the 1-based slot numbers
     * @return the candies that were discarded
     */
    public List<Candy> discard(List<Integer> slotNumbers) {
        List<Candy> removed = player.getInventory().discardMultiple(slotNumbers);
        fireChanged();
        return removed;
    }

    /**
     * Finds the accessible factories that make a candy.
     *
     * @param candy the candy (type and flavor)
     * @return the matching factories
     */
    public List<Factory> findFactories(Candy candy) {
        return world.getFactoriesProducing(candy);
    }

    /** @return the houses the player can currently reach */
    public List<House> getVisibleHouses() {
        return world.getVisibleHouses();
    }

    /**
     * Creates the leaderboard entry for the player's current stats.
     *
     * @return the entry (name, star rank, days spent, total steps)
     */
    public LeaderboardEntry createLeaderboardEntry() {
        return new LeaderboardEntry(player.getName(), player.getRank().getStars(), day, player.getTotalSteps());
    }
}
