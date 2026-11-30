import java.nio.file.Path;
import javax.swing.SwingUtilities;

/**
 * Entry point of Candy Courier (MCO2): opens the window with the title screen.
 */
public class Main {

    /**
     * Starts the game.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            GameController controller = new GameController(frame, Path.of("leaderboard.txt"));
            controller.showTitle();
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
