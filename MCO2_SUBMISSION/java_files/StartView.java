import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * The title screen: the player types a name and starts a new game, opens the leaderboard or quits.
 */
public class StartView extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JTextField nameField = new JTextField(18);

    /**
     * Builds the title screen.
     *
     * @param controller the controller that handles the buttons
     */
    public StartView(GameController controller) {
        setLayout(new BorderLayout());
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("CANDY COURIER", SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 56));
        title.setForeground(Theme.HEADER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Deliver candies, climb the ranks and become a 5-star courier!", SwingConstants.CENTER);
        subtitle.setFont(Theme.font(Font.PLAIN, 18));
        subtitle.setForeground(Theme.TEXT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel candies = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        candies.setOpaque(false);
        // A row of sample candies as decoration
        Flavor[] flavors = {Flavor.UBE, Flavor.MANGO, Flavor.PANDAN, Flavor.MACAPUNO, Flavor.TABLEA, Flavor.JACKFRUIT};
        CandyType[] types = {CandyType.LOLLIPOP, CandyType.GUMMY, CandyType.MARSHMALLOW, CandyType.PASTILLAS,
            CandyType.YEMA, CandyType.POLVORON};
        for (int i = 0; i < types.length; i++) {
            candies.add(new JLabel(CandyIcon.of(new Candy(types[i], flavors[i]), 64)));
        }
        candies.add(new JLabel(CandyIcon.of(Candy.plain(CandyType.CANDY_CORN), 64)));
        candies.add(new JLabel(CandyIcon.of(Candy.plain(CandyType.CANDY_CANE), 64)));
        candies.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel prompt = new JLabel("Enter your name", SwingConstants.CENTER);
        prompt.setFont(Theme.font(Font.BOLD, 16));
        prompt.setForeground(Theme.HEADER);
        prompt.setAlignmentX(Component.CENTER_ALIGNMENT);
        nameField.setFont(Theme.font(Font.PLAIN, 20));
        nameField.setHorizontalAlignment(SwingConstants.CENTER);
        nameField.setMaximumSize(new Dimension(340, 44));
        nameField.setPreferredSize(new Dimension(340, 44));
        nameField.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton start = Theme.button("Start Game", Theme.ACCENT, Color.WHITE);
        JButton board = Theme.button("Leaderboard", Color.WHITE, Theme.HEADER);
        JButton quit = Theme.button("Quit", new Color(236, 239, 241), Theme.NEUTRAL);
        for (JButton b : new JButton[] {start, board, quit}) {
            b.setMaximumSize(new Dimension(340, 46));
            b.setPreferredSize(new Dimension(340, 46));
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
        }
        start.addActionListener(e -> controller.startGame(nameField.getText()));
        nameField.addActionListener(e -> controller.startGame(nameField.getText()));
        board.addActionListener(e -> controller.openLeaderboard());
        quit.addActionListener(e -> controller.exit());

        center.add(Box.createVerticalGlue());
        center.add(title);
        center.add(Box.createVerticalStrut(8));
        center.add(subtitle);
        center.add(Box.createVerticalStrut(30));
        center.add(candies);
        center.add(Box.createVerticalStrut(36));
        center.add(prompt);
        center.add(Box.createVerticalStrut(8));
        center.add(nameField);
        center.add(Box.createVerticalStrut(18));
        center.add(start);
        center.add(Box.createVerticalStrut(10));
        center.add(board);
        center.add(Box.createVerticalStrut(10));
        center.add(quit);
        center.add(Box.createVerticalGlue());
        add(center, BorderLayout.CENTER);
        setPreferredSize(new Dimension(1100, 760));
    }

    /**
     * Draws the soft gradient background.
     *
     * @param g the graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, new Color(255, 240, 248), 0, getHeight(), new Color(237, 224, 250)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
