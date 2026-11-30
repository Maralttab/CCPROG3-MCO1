import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.TreeMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * The player's bag. Every slot holds exactly one candy.
 */
public class Inventory {
    private final List<Candy> slots = new ArrayList<>();
    private int capacity;

    /**
     * Creates an empty inventory.
     *
     * <p><b>Pre-condition:</b> capacity is positive.<br>
     * <b>Post-condition:</b> an empty inventory with the given number of slots exists.</p>
     *
     * @param capacity the number of slots
     */
    public Inventory(int capacity) {
        this.capacity = capacity;
    }

    /** @return the total number of slots */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Changes the number of slots (used when the player ranks up).
     *
     * <p><b>Pre-condition:</b> newCapacity is not less than the number of candies carried.<br>
     * <b>Post-condition:</b> the inventory has newCapacity slots; carried candies are unchanged.</p>
     *
     * @param newCapacity the new number of slots
     */
    public void setCapacity(int newCapacity) {
        if (newCapacity >= slots.size()) {
            this.capacity = newCapacity;
        }
    }

    /** @return the number of slots currently holding candy */
    public int getUsedSlots() {
        return slots.size();
    }

    /** @return true if no more candy can be added */
    public boolean isFull() {
        return slots.size() >= capacity;
    }

    /**
     * Adds one candy to the inventory.
     *
     * <p><b>Pre-condition:</b> candy is not null.<br>
     * <b>Post-condition:</b> the candy is stored if there was space; otherwise nothing changes.</p>
     *
     * @param candy the candy to store
     * @return true if the candy was stored, false if the inventory was full
     */
    public boolean add(Candy candy) {
        if (isFull()) {
            return false;
        }
        slots.add(candy);
        return true;
    }

    /**
     * Counts how many candies of a type are carried.
     *
     * @param type the candy type
     * @return the quantity carried
     */
    public int count(Candy type) {
        int n = 0;
        for (Candy c : slots) {
            if (c == type) {
                n++;
            }
        }
        return n;
    }

    /**
     * Finds what is missing for an order. Items asking for a specific flavor are matched first, and the
     * candies left over are then used for items that accept any flavor of a type.
     *
     * <p><b>Post-condition:</b> the inventory is not changed.</p>
     *
     * @param order the order to check
     * @return one line per order item that cannot be fulfilled (empty if the order can be fulfilled)
     */
    public List<String> findShortages(Order order) {
        // Count what is carried, so candies can be "used up" while checking each order item
        Map<Candy, Integer> left = new TreeMap<>();
        for (Candy c : slots) {
            left.merge(c, 1, Integer::sum);
        }
        List<String> shortages = new ArrayList<>();
        for (OrderItem item : order.getItems()) {
            // Pass 1: items that ask for one exact candy are matched first, so their candies are reserved
            if (!item.isAnyFlavor()) {
                Candy candy = item.toCandy();
                int have = left.getOrDefault(candy, 0);
                if (have < item.getQuantity()) {
                    shortages.add(item.describe() + ": you have " + have);
                }
                left.put(candy, Math.max(0, have - item.getQuantity()));
            }
        }
        for (OrderItem item : order.getItems()) {
            // Pass 2: items that accept any flavor use whatever is left of that candy type
            if (item.isAnyFlavor()) {
                int have = 0;
                for (Map.Entry<Candy, Integer> e : left.entrySet()) {
                    if (item.matches(e.getKey())) {
                        have += e.getValue();
                    }
                }
                if (have < item.getQuantity()) {
                    shortages.add(item.describe() + ": you have " + have);
                }
                int toUse = item.getQuantity();
                for (Map.Entry<Candy, Integer> e : left.entrySet()) {
                    if (toUse > 0 && item.matches(e.getKey())) {
                        int used = Math.min(toUse, e.getValue());
                        e.setValue(e.getValue() - used);
                        toUse -= used;
                    }
                }
            }
        }
        return shortages;
    }

    /**
     * Checks whether the inventory has enough candy to fulfil an order.
     *
     * @param order the order to check
     * @return true if every order item can be fulfilled at the same time
     */
    public boolean hasAll(Order order) {
        return findShortages(order).isEmpty();
    }

    /**
     * Removes the candies required by an order. Items asking for a specific flavor take their candies
     * first; items that accept any flavor then take the first matching candies in slot order.
     *
     * <p><b>Pre-condition:</b> hasAll(order) is true.<br>
     * <b>Post-condition:</b> the ordered quantities of each candy are removed.</p>
     *
     * @param order the order being delivered
     */
    public void removeOrder(Order order) {
        for (OrderItem item : order.getItems()) {
            if (!item.isAnyFlavor()) {
                for (int i = 0; i < item.getQuantity(); i++) {
                    slots.remove(item.toCandy());
                }
            }
        }
        for (OrderItem item : order.getItems()) {
            if (item.isAnyFlavor()) {
                int toRemove = item.getQuantity();
                Iterator<Candy> it = slots.iterator();
                while (it.hasNext() && toRemove > 0) {
                    if (item.matches(it.next())) {
                        it.remove();
                        toRemove--;
                    }
                }
            }
        }
    }

    /**
     * Gets the candy in a slot.
     *
     * @param slotNumber the 1-based slot number
     * @return the candy, or null if the slot number is not an occupied slot
     */
    public Candy getCandyAt(int slotNumber) {
        if (slotNumber < 1 || slotNumber > slots.size()) {
            return null;
        }
        return slots.get(slotNumber - 1);
    }

    /**
     * Discards the candy in one slot.
     *
     * <p><b>Post-condition:</b> the candy is removed if the slot number was valid.</p>
     *
     * @param slotNumber the 1-based slot number
     * @return the discarded candy, or null if the slot number was invalid
     */
    public Candy discard(int slotNumber) {
        if (slotNumber < 1 || slotNumber > slots.size()) {
            return null;
        }
        return slots.remove(slotNumber - 1);
    }

    /**
     * Discards the candies in several slots at once. Invalid and duplicate numbers are skipped.
     *
     * <p><b>Post-condition:</b> every distinct, valid slot number's candy is removed.</p>
     *
     * @param slotNumbers the 1-based slot numbers to discard
     * @return the candies that were discarded
     */
    public List<Candy> discardMultiple(Collection<Integer> slotNumbers) {
        TreeSet<Integer> valid = new TreeSet<>(java.util.Collections.reverseOrder());
        for (int n : slotNumbers) {
            if (n >= 1 && n <= slots.size()) {
                valid.add(n);
            }
        }
        List<Candy> removed = new ArrayList<>();
        for (int n : valid) {
            removed.add(slots.remove(n - 1));
        }
        return removed;
    }

    /**
     * Gets the candies carried, in slot order.
     *
     * @return a read-only list of the candies (slot 1 first)
     */
    public List<Candy> getCandies() {
        return java.util.Collections.unmodifiableList(slots);
    }

    /**
     * Counts the carried candies that satisfy an order item (without reserving them).
     *
     * @param item the order item
     * @return how many carried candies match the item
     */
    public int countMatching(OrderItem item) {
        int n = 0;
        for (Candy c : slots) {
            if (item.matches(c)) {
                n++;
            }
        }
        return n;
    }
}
