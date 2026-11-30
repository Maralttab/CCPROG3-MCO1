import java.util.Collections;
import java.util.List;

/**
 * What happened when the player tried to deliver an order.
 */
public class DeliveryResult {

    /** The possible outcomes of a delivery attempt. */
    public enum Status { DELIVERED, ALREADY_DELIVERED, NOT_ENOUGH_CANDY }

    private final Status status;
    private final int xpGained;
    private final List<String> shortages;
    private final Rank promotedFrom;
    private final Rank promotedTo;
    private final List<Factory> openedFactories;
    private final boolean gameCompleted;

    /**
     * Creates a delivery result.
     *
     * @param status          the outcome
     * @param xpGained        the XP earned (0 unless delivered)
     * @param shortages       what was missing (empty unless there was not enough candy)
     * @param promotedFrom    the rank before the delivery
     * @param promotedTo      the rank after the delivery
     * @param openedFactories the factories that opened because of a promotion
     * @param gameCompleted   true if this delivery finished the game
     */
    public DeliveryResult(Status status, int xpGained, List<String> shortages, Rank promotedFrom,
                          Rank promotedTo, List<Factory> openedFactories, boolean gameCompleted) {
        this.status = status;
        this.xpGained = xpGained;
        this.shortages = shortages;
        this.promotedFrom = promotedFrom;
        this.promotedTo = promotedTo;
        this.openedFactories = openedFactories;
        this.gameCompleted = gameCompleted;
    }

    /** @return the outcome of the delivery */
    public Status getStatus() {
        return status;
    }

    /** @return the XP earned */
    public int getXpGained() {
        return xpGained;
    }

    /** @return the lines describing what was missing */
    public List<String> getShortages() {
        return Collections.unmodifiableList(shortages);
    }

    /** @return the rank before the delivery */
    public Rank getRankBefore() {
        return promotedFrom;
    }

    /** @return the rank after the delivery */
    public Rank getRankAfter() {
        return promotedTo;
    }

    /** @return true if the delivery promoted the player */
    public boolean isPromotion() {
        return promotedFrom != promotedTo;
    }

    /** @return the factories that opened because of a promotion */
    public List<Factory> getOpenedFactories() {
        return Collections.unmodifiableList(openedFactories);
    }

    /** @return true if this delivery completed the game */
    public boolean isGameCompleted() {
        return gameCompleted;
    }
}
