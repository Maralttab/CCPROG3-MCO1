/**
 * What happened when the player tried to move.
 */
public class MoveResult {

    /** The possible outcomes of a move. */
    public enum Status { MOVED, BLOCKED_BORDER, DIAGONAL_LOCKED }

    private final Status status;
    private final String message;
    private final Building building;

    /**
     * Creates a move result.
     *
     * @param status   the outcome
     * @param message  the feedback text for the player
     * @param building the building on the destination tile, or null
     */
    public MoveResult(Status status, String message, Building building) {
        this.status = status;
        this.message = message;
        this.building = building;
    }

    /** @return the outcome of the move */
    public Status getStatus() {
        return status;
    }

    /** @return the feedback text for the player */
    public String getMessage() {
        return message;
    }

    /** @return the building on the tile the player moved to, or null */
    public Building getBuilding() {
        return building;
    }

    /** @return true if the player actually moved */
    public boolean isMoved() {
        return status == Status.MOVED;
    }
}
