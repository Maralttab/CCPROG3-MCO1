import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import javax.swing.JOptionPane;

/**
 * The controller of Candy Courier. It receives what the player does in the views, tells the model to
 * change and then updates the views with feedback. It is also the {@link BuildingVisitor} that decides
 * which screen opens for each kind of building.
 */
public class GameController implements BuildingVisitor {
    private final MainFrame frame;
    private final Path leaderboardFile;
    private GameModel model;
    private GameView gameView;

    /**
     * Creates the controller.
     *
     * @param frame           the game window
     * @param leaderboardFile the text file that stores the leaderboard
     */
    public GameController(MainFrame frame, Path leaderboardFile) {
        this.frame = frame;
        this.leaderboardFile = leaderboardFile;
    }

    /**
     * Shows the title screen.
     */
    public void showTitle() {
        model = null;
        gameView = null;
        frame.setScreen(new StartView(this));
    }

    /**
     * Starts a new game for a player.
     *
     * <p><b>Post-condition:</b> if the name is not blank a new game starts and its screen is shown;
     * otherwise the player is asked again.</p>
     *
     * @param name the name typed by the player
     */
    public void startGame(String name) {
        if (name == null || name.isBlank()) {
            JOptionPane.showMessageDialog(frame, "Please enter your name to start.", "Name needed",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        // A new game: create the model, then the game screen that listens to it
        model = new GameModel(name, new Random());
        gameView = new GameView(this, model);
        frame.setScreen(gameView);
        gameView.setFeedback("Welcome, " + model.getPlayer().getName()
                + "! Deliver candies to climb the ranks and become a 5-star courier.", FeedbackType.INFO);
        gameView.focusMap();
    }

    /**
     * Moves the player and reacts to what is on the new tile.
     *
     * @param direction the direction to move in
     */
    public void move(Direction direction) {
        if (model == null) {
            return;
        }
        // Ask the model to move; it enforces the border and the diagonal rule
        MoveResult result = model.move(direction);
        if (!result.isMoved()) {
            gameView.setFeedback(result.getMessage(), FeedbackType.ERROR);
            return;
        }
        gameView.setFeedback(result.getMessage(), FeedbackType.INFO);
        // If the new tile has a building, the building picks its own screen through the visitor
        Building building = result.getBuilding();
        if (building == null) {
            return;
        }
        if (building.promptsOnVisit()) {
            building.accept(this);
        } else {
            gameView.setFeedback("You pass by " + building.getName() + " (already delivered).", FeedbackType.INFO);
        }
    }

    /**
     * Visits the building on the player's tile, if there is one.
     */
    public void interact() {
        if (model == null) {
            return;
        }
        Building building = model.getBuildingHere();
        if (building == null) {
            gameView.setFeedback("There is no building on this tile.", FeedbackType.ERROR);
        } else {
            building.accept(this);
        }
    }

    /**
     * Asks whether to enter a factory and opens the factory screen.
     *
     * @param factory the factory visited
     */
    @Override
    public void visit(Factory factory) {
        // The player is asked whether to enter the factory; declining just keeps roaming
        int answer = JOptionPane.showConfirmDialog(frame, "You arrived at " + factory.getName()
                + ".\nDo you want to enter the factory?", factory.getName(), JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            gameView.setFeedback("You stay outside " + factory.getName() + ". You may stay here or keep roaming.",
                    FeedbackType.INFO);
            return;
        }
        // Open the factory screen and wait until the player leaves it
        Theme.showDialog(frame, factory.getName(), new FactoryPanel(this, model, factory));
        gameView.setFeedback("You left " + factory.getName() + ".", FeedbackType.INFO);
        gameView.focusMap();
    }

    /**
     * Opens the house screen, or reports that the order was already delivered.
     *
     * @param house the house visited
     */
    @Override
    public void visit(House house) {
        if (house.isDelivered()) {
            gameView.setFeedback(house.getName() + " has already received its order.", FeedbackType.INFO);
            return;
        }
        Theme.showDialog(frame, house.getName(), new HousePanel(this, model, house));
        gameView.focusMap();
    }

    /**
     * Asks whether the player is ready to end the day and, if so, starts the next day.
     *
     * @param home the home visited
     */
    @Override
    public void visit(PlayerHome home) {
        int answer = JOptionPane.showConfirmDialog(frame, "You are at your home.\nAre you ready to call it a day?",
                "Home", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            gameView.setFeedback(model.endDay(), FeedbackType.SUCCESS);
        } else {
            gameView.setFeedback("You decide to keep going. You may stay here or continue roaming.", FeedbackType.INFO);
        }
    }

    /**
     * Picks up the chosen candies in a factory.
     *
     * @param factory the factory
     * @param tiles   the chosen slots as {row, column} pairs
     * @return a summary of what was picked up
     */
    public PickSummary pickUp(Factory factory, List<int[]> tiles) {
        return model.pickUp(factory, tiles);
    }

    /**
     * Tries to deliver a house's order and shows the result as feedback.
     *
     * @param house the house
     * @return what happened
     */
    public DeliveryResult attemptDelivery(House house) {
        DeliveryResult result = model.deliver(house);
        if (result.getStatus() == DeliveryResult.Status.DELIVERED) {
            gameView.setFeedback("Successfully delivered order to " + house.getName() + "! You gained "
                    + result.getXpGained() + " XP.", FeedbackType.SUCCESS);
        } else if (result.getStatus() == DeliveryResult.Status.NOT_ENOUGH_CANDY) {
            gameView.setFeedback("You do not have enough candy to make this delivery.", FeedbackType.ERROR);
        }
        return result;
    }

    /**
     * Announces a promotion and ends the game if the delivery completed it.
     *
     * @param result the result of a successful delivery
     */
    public void afterDelivery(DeliveryResult result) {
        // Announce everything the promotion unlocks
        if (result.isPromotion()) {
            Rank now = result.getRankAfter();
            StringBuilder sb = new StringBuilder("You are now a " + now + " courier!\n\n");
            sb.append("- The world is now ").append(now.getWorldSize()).append("x").append(now.getWorldSize()).append(".\n");
            sb.append("- Factory candy grids are now ").append(now.getProductionSize()).append("x")
                    .append(now.getProductionSize()).append(" (new slots stay empty until the next day).\n");
            sb.append("- You can now carry up to ").append(now.getInventoryCapacity()).append(" candies.\n");
            if (now.isDiagonalAllowed() && !result.getRankBefore().isDiagonalAllowed()) {
                sb.append("- You can now move diagonally!\n");
            }
            for (Factory f : result.getOpenedFactories()) {
                sb.append("- ").append(f.getName()).append(" has opened at ")
                        .append(model.getWorld().describeLocation(f.getX(), f.getY())).append(".\n");
            }
            if (now != Rank.FIVE_STAR) {
                sb.append("- New houses with new orders appeared at the edge of the world.");
            }
            JOptionPane.showMessageDialog(frame, sb.toString(), "RANK UP!", JOptionPane.INFORMATION_MESSAGE);
        }
        // 5-star with every order delivered: end the game and record the stats
        if (result.isGameCompleted()) {
            finishGame(true);
        } else {
            gameView.focusMap();
        }
    }

    /**
     * Discards candies from the inventory.
     *
     * @param slotNumbers the 1-based slots to discard
     * @return the candies that were discarded
     */
    public List<Candy> discard(List<Integer> slotNumbers) {
        List<Candy> removed = model.discard(slotNumbers);
        gameView.setFeedback("You discarded " + removed.size() + (removed.size() == 1 ? " candy." : " candies."),
                FeedbackType.INFO);
        return removed;
    }

    /** Opens the search screen. */
    public void openSearch() {
        if (model != null) {
            Theme.showDialog(frame, "Search Candies", new SearchPanel(model));
            gameView.focusMap();
        }
    }

    /** Opens the orders screen. */
    public void openOrders() {
        if (model != null) {
            Theme.showDialog(frame, "Orders", new OrdersPanel(model));
            gameView.focusMap();
        }
    }

    /** Opens the inventory screen. */
    public void openInventory() {
        if (model != null) {
            Theme.showDialog(frame, "Inventory", new InventoryPanel(this, model));
            gameView.focusMap();
        }
    }

    /** Opens the player information screen. */
    public void openPlayerInfo() {
        if (model != null) {
            Theme.showDialog(frame, "Player Info", new PlayerInfoPanel(model));
            gameView.focusMap();
        }
    }

    /**
     * Opens the leaderboard read from the leaderboard file.
     */
    public void openLeaderboard() {
        Leaderboard board;
        try {
            board = Leaderboard.load(leaderboardFile);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "The leaderboard file could not be read.", "Leaderboard",
                    JOptionPane.ERROR_MESSAGE);
            board = new Leaderboard();
        }
        Theme.showDialog(frame, "Leaderboard", LeaderboardPanel.dialogContent(board));
    }

    /**
     * Asks for confirmation and quits the game properly, recording the player's stats.
     */
    public void quitGame() {
        if (model == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(frame, "Are you sure you want to quit?\nYour stats will be recorded in the leaderboard.",
                "Quit Game", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            finishGame(false);
        }
    }

    /**
     * Records the player's stats in the leaderboard file and shows the result screen.
     *
     * @param completed true if the game was completed, false if the player quit
     */
    private void finishGame(boolean completed) {
        Leaderboard board;
        boolean saved = true;
        try {
            board = Leaderboard.load(leaderboardFile);
        } catch (IOException e) {
            board = new Leaderboard();
            saved = false;
        }
        // Add this player to the leaderboard (kept sorted by the ranking rules) and save the file
        LeaderboardEntry entry = model.createLeaderboardEntry();
        board.add(entry);
        // Remember where the new entry landed so the results screen can highlight it
        int position = board.getEntries().indexOf(entry);
        try {
            board.save(leaderboardFile);
        } catch (IOException e) {
            saved = false;
        }
        frame.setScreen(new ResultView(this, model, completed, board, position, saved));
    }

    /**
     * Closes the program.
     */
    public void exit() {
        System.exit(0);
    }
}
