/**
 * One line of an order: a quantity of candy of one type, either of one specific flavor
 * (e.g. "5 x Lollipop (Ube)"), of any flavor (e.g. "2 x Gummy (any flavor)"), or of a candy
 * without a flavor (e.g. "4 x Candy Corn"). Order items are immutable.
 */
public class OrderItem {
    private final CandyType type;
    private final Flavor flavor;
    private final boolean anyFlavor;
    private final int quantity;

    /**
     * Creates an order item.
     *
     * @param type      the kind of candy
     * @param flavor    the required flavor, or null (for any flavor, or for candy without flavors)
     * @param anyFlavor true if every flavor of the type is accepted
     * @param quantity  how many candies are required
     */
    private OrderItem(CandyType type, Flavor flavor, boolean anyFlavor, int quantity) {
        this.type = type;
        this.flavor = flavor;
        this.anyFlavor = anyFlavor;
        this.quantity = quantity;
    }

    /**
     * Creates an item that requires one specific candy (a flavored candy or a plain one).
     *
     * <p><b>Pre-condition:</b> candy is not null and quantity is positive.</p>
     *
     * @param candy    the exact candy required
     * @param quantity how many are required
     * @return the order item
     */
    public static OrderItem specific(Candy candy, int quantity) {
        return new OrderItem(candy.getType(), candy.getFlavor(), false, quantity);
    }

    /**
     * Creates an item that accepts any flavor of a candy type.
     *
     * <p><b>Pre-condition:</b> type has flavors and quantity is positive.</p>
     *
     * @param type     the kind of candy
     * @param quantity how many are required
     * @return the order item
     * @throws IllegalArgumentException if the type has no flavors
     */
    public static OrderItem anyFlavor(CandyType type, int quantity) {
        if (!type.hasFlavors()) {
            throw new IllegalArgumentException(type + " has no flavors.");
        }
        return new OrderItem(type, null, true, quantity);
    }

    /** @return the kind of candy required */
    public CandyType getType() {
        return type;
    }

    /** @return true if every flavor of the type is accepted */
    public boolean isAnyFlavor() {
        return anyFlavor;
    }

    /** @return the number of candies required */
    public int getQuantity() {
        return quantity;
    }

    /**
     * Gets the exact candy this item requires.
     *
     * <p><b>Pre-condition:</b> this item does not accept any flavor.</p>
     *
     * @return the required candy
     * @throws IllegalStateException if the item accepts any flavor
     */
    public Candy toCandy() {
        if (anyFlavor) {
            throw new IllegalStateException("This item accepts any flavor.");
        }
        return new Candy(type, flavor);
    }

    /**
     * Checks whether a candy satisfies this item.
     *
     * @param candy the candy to check
     * @return true if the candy has the required type and (unless any flavor is accepted) flavor
     */
    public boolean matches(Candy candy) {
        return candy.getType() == type && (anyFlavor || candy.getFlavor() == flavor);
    }

    /**
     * Checks whether another item asks for the same kind of candy (ignoring the quantity).
     *
     * @param other the other item
     * @return true if both items have the same type, flavor and flavor rule
     */
    public boolean sameRequirement(OrderItem other) {
        return type == other.type && flavor == other.flavor && anyFlavor == other.anyFlavor;
    }

    /**
     * Creates a copy of this item with another quantity.
     *
     * @param newQuantity the new quantity
     * @return the new item
     */
    public OrderItem withQuantity(int newQuantity) {
        return new OrderItem(type, flavor, anyFlavor, newQuantity);
    }

    /**
     * Describes the item, e.g. "5 x Lollipop (Ube)", "2 x Gummy (any flavor)" or "4 x Candy Corn".
     *
     * @return the readable description
     */
    public String describe() {
        String what = type.toString();
        if (anyFlavor) {
            what += " (any flavor)";
        } else if (flavor != null) {
            what += " (" + flavor + ")";
        }
        return quantity + " x " + what;
    }
}
