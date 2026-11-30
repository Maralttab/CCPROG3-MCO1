import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * The window of the game. It shows one screen (a panel) at a time.
 */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the game window (not yet visible).
     */
    public MainFrame() {
        super("Candy Courier");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 760));
    }

    /**
     * Replaces what the window shows.
     *
     * <p><b>Post-condition:</b> the window shows only the given screen.</p>
     *
     * @param screen the screen to show
     */
    public void setScreen(JPanel screen) {
        getContentPane().removeAll();
        getContentPane().add(screen);
        getContentPane().revalidate();
        getContentPane().repaint();
    }
}
