/**
 * Something that wants to know when the game model changes (a view).
 */
public interface GameListener {

    /**
     * Called after the model changed, so the listener can redraw what it shows.
     */
    void modelChanged();
}
