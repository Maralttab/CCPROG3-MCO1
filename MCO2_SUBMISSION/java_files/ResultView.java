import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * The screen shown when a game ends: a message, the player's final stats and the leaderboard.
 */
public class ResultView extends JPanel {
    private static final long serialVersionUID = 1L;

    /**
     * Builds the result screen.
     *
     * @param controller the controller that handles the buttons
     * @param model      the finished game
     * @param completed  true if the game was completed (5-star and every order delivered), false if the player quit
     * @param board      the leaderboard including the player's new entry
     * @param position   the position of the player's entry in the leaderboard (0 is the best)
     * @param saved      true if the leaderboard file was written successfully
     */
    public ResultView(GameController controller, GameModel model, boolean completed, Leaderboard board,
                      int position, boolean saved) {
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        setPreferredSize(new Dimension(1100, 760));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(completed ? Theme.ACCENT : Theme.HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel(completed ? "Congratulations, " + model.getPlayer().getName() + "! You are a 5-star courier!"
                : "Thanks for playing, " + model.getPlayer().getName() + "!");
        title.setFont(Theme.font(Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(completed ? "Every order has been delivered. The game is complete!"
                : "Here are your final stats.");
        sub.setFont(Theme.font(Font.PLAIN, 16));
        sub.setForeground(new Color(243, 229, 245));
        JPanel texts = new JPanel(new GridLayout(2, 1));
        texts.setOpaque(false);
        texts.add(title);
        texts.add(sub);
        header.add(texts, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(16, 0));
        middle.setOpaque(false);
        middle.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        // Left: the final stats (the same facts as View Player Info); right: the leaderboard with the new entry highlighted
        Player p = model.getPlayer();
        JPanel stats = new JPanel(new GridLayout(0, 2, 8, 10));
        stats.setOpaque(false);
        addStat(stats, "Player name", p.getName());
        addStat(stats, "Star rank", p.getRank().toString());
        addStat(stats, "Total XP", String.valueOf(p.getTotalXp()));
        addStat(stats, "XP needed for next rank", p.getRank().next() == null ? "None (highest rank)"
                : String.valueOf(p.getXpToNextRank()));
        addStat(stats, "Days spent", String.valueOf(model.getDay()));
        addStat(stats, "Total steps", String.valueOf(p.getTotalSteps()));
        addStat(stats, "Leaderboard position", "#" + board.getRankAt(position));
        JPanel statsTop = new JPanel(new BorderLayout());
        statsTop.setOpaque(false);
        statsTop.add(stats, BorderLayout.NORTH);
        JPanel left = Theme.card("Your final stats", statsTop);
        left.setPreferredSize(new Dimension(430, 0));
        middle.add(left, BorderLayout.WEST);
        middle.add(Theme.card("Leaderboard" + (saved ? "" : " (could not be saved to the file)"),
                new LeaderboardPanel(board, position)), BorderLayout.CENTER);
        add(middle, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttons.setOpaque(false);
        JButton again = Theme.button("Back to Title", Theme.ACCENT, Color.WHITE);
        JButton quit = Theme.button("Exit", new Color(236, 239, 241), Theme.NEUTRAL);
        again.setPreferredSize(new Dimension(180, 44));
        quit.setPreferredSize(new Dimension(180, 44));
        again.addActionListener(e -> controller.showTitle());
        quit.addActionListener(e -> controller.exit());
        buttons.add(again);
        buttons.add(quit);
        add(buttons, BorderLayout.SOUTH);
    }

    /**
     * Adds one "label, value" pair to the stats list.
     *
     * @param panel the panel to add to
     * @param label the name of the stat
     * @param value the value of the stat
     */
    private void addStat(JPanel panel, String label, String value) {
        JLabel l = new JLabel(label + ":", SwingConstants.LEFT);
        l.setFont(Theme.font(Font.PLAIN, 14));
        l.setForeground(Color.GRAY);
        JLabel v = new JLabel(value, SwingConstants.LEFT);
        v.setFont(Theme.font(Font.BOLD, 15));
        v.setForeground(Theme.HEADER);
        panel.add(l);
        panel.add(v);
    }
}
