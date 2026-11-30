import java.util.List;

/**
 * A house whose residents order candy to be delivered once.
 */
public class House extends Building {
    private final Order order;
    private boolean delivered;

    /**
     * Creates a house with an order.
     *
     * <p><b>Pre-condition:</b> order is not null.<br>
     * <b>Post-condition:</b> the house is waiting for its delivery.</p>
     *
     * @param name  the name of the house
     * @param x     the x-coordinate relative to home
     * @param y     the y-coordinate relative to home
     * @param order the candies ordered and the XP reward
     */
    public House(String name, int x, int y, Order order) {
        super(name, x, y);
        this.order = order;
    }

    /** @return the order of this house */
    public Order getOrder() {
        return order;
    }

    /** @return true if the order was already delivered */
    public boolean isDelivered() {
        return delivered;
    }

    /**
     * A delivered house no longer prompts the player when visited.
     *
     * @return true only while the order is still pending
     */
    @Override
    public boolean promptsOnVisit() {
        return !delivered;
    }

    /**
     * Lists what the player is still missing for this order.
     *
     * @param player the player who would deliver
     * @return one line per missing item (empty if the order can be delivered)
     */
    public List<String> getShortages(Player player) {
        return player.getInventory().findShortages(order);
    }

    /**
     * Delivers the order: the candies are removed, the house is marked delivered and the player earns XP.
     *
     * <p><b>Pre-condition:</b> the house is not delivered yet and the player has every ordered candy.<br>
     * <b>Post-condition:</b> delivered is true and the player's XP increased by the order's reward.</p>
     *
     * @param player the player delivering the order
     * @return the XP earned
     * @throws IllegalStateException if the delivery is not possible
     */
    public int deliver(Player player) {
        if (delivered || !getShortages(player).isEmpty()) {
            throw new IllegalStateException("The order cannot be delivered.");
        }
        player.getInventory().removeOrder(order);
        delivered = true;
        player.addXp(order.getXpReward());
        return order.getXpReward();
    }

    /**
     * Lets a visitor handle this house.
     *
     * @param visitor the visitor that handles the building
     */
    @Override
    public void accept(BuildingVisitor visitor) {
        visitor.visit(this);
    }
}
