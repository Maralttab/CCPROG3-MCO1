import java.util.Collections;
import java.util.List;

/**
 * The result of picking several candies in a factory.
 */
public class PickSummary {
    private final List<Candy> picked;
    private final int vacantSkipped;
    private final boolean stoppedByFullInventory;

    /**
     * Creates a summary.
     *
     * @param picked                 the candies that were picked up
     * @param vacantSkipped          how many chosen slots were already vacant
     * @param stoppedByFullInventory true if picking stopped because the inventory became full
     */
    public PickSummary(List<Candy> picked, int vacantSkipped, boolean stoppedByFullInventory) {
        this.picked = picked;
        this.vacantSkipped = vacantSkipped;
        this.stoppedByFullInventory = stoppedByFullInventory;
    }

    /** @return the candies that were picked up */
    public List<Candy> getPicked() {
        return Collections.unmodifiableList(picked);
    }

    /** @return how many chosen slots were vacant */
    public int getVacantSkipped() {
        return vacantSkipped;
    }

    /** @return true if the inventory was full before every chosen candy could be picked */
    public boolean isStoppedByFullInventory() {
        return stoppedByFullInventory;
    }

    /**
     * Describes the result as feedback text for the player.
     *
     * @return the message
     */
    public String describe() {
        StringBuilder sb = new StringBuilder();
        if (picked.isEmpty()) {
            sb.append("You did not pick up any candy.");
        } else {
            sb.append("You picked up ").append(picked.size()).append(picked.size() == 1 ? " candy." : " candies.");
        }
        if (vacantSkipped > 0) {
            sb.append(" ").append(vacantSkipped).append(vacantSkipped == 1 ? " slot was" : " slots were").append(" vacant.");
        }
        if (stoppedByFullInventory) {
            sb.append(" Your inventory is full, so the remaining candies were left behind.");
        }
        return sb.toString();
    }
}
