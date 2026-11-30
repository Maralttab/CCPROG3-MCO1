import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the candies a house orders and the XP rewarded for delivering them.
 */
public class Order {
    private final List<OrderItem> items = new ArrayList<>();
    private final int xpReward;

    /**
     * Creates an empty order.
     *
     * <p><b>Pre-condition:</b> xpReward is positive.<br>
     * <b>Post-condition:</b> an order with no items and the given reward exists.</p>
     *
     * @param xpReward the XP the player earns after delivering this order
     */
    public Order(int xpReward) {
        this.xpReward = xpReward;
    }

    /**
     * Adds a quantity of one specific candy (a given flavor, or a candy without flavor).
     *
     * <p><b>Pre-condition:</b> candy is not null and quantity is positive.<br>
     * <b>Post-condition:</b> the order requires the given quantity more of the candy.</p>
     *
     * @param candy    the exact candy ordered
     * @param quantity how many of the candy are ordered
     * @return this order, so that calls can be chained
     */
    public Order addItem(Candy candy, int quantity) {
        add(OrderItem.specific(candy, quantity));
        return this;
    }

    /**
     * Adds a quantity of a candy type in any flavor.
     *
     * <p><b>Pre-condition:</b> type has flavors and quantity is positive.<br>
     * <b>Post-condition:</b> the order requires the given quantity more of the type, in any flavor.</p>
     *
     * @param type     the candy type ordered
     * @param quantity how many candies of the type are ordered
     * @return this order, so that calls can be chained
     */
    public Order addAnyFlavor(CandyType type, int quantity) {
        add(OrderItem.anyFlavor(type, quantity));
        return this;
    }

    /**
     * Adds an item, merging it with an item that asks for the same candy.
     *
     * @param item the item to add
     */
    private void add(OrderItem item) {
        // Merge with an existing item that asks for the same candy
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).sameRequirement(item)) {
                items.set(i, item.withQuantity(items.get(i).getQuantity() + item.getQuantity()));
                return;
            }
        }
        items.add(item);
    }

    /**
     * Gets the lines of this order.
     *
     * @return a read-only list of the order items, in the order they were added
     */
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /** @return the XP rewarded for delivering this order */
    public int getXpReward() {
        return xpReward;
    }

    /**
     * Gets the total number of candies in this order.
     *
     * @return the sum of all quantities
     */
    public int getTotalQuantity() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    /**
     * Describes the order as text, e.g. "4 x Candy Corn, 2 x Gummy (any flavor)".
     *
     * @return the readable list of ordered candies
     */
    public String describe() {
        StringBuilder sb = new StringBuilder();
        for (OrderItem item : items) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(item.describe());
        }
        return sb.toString();
    }
}
