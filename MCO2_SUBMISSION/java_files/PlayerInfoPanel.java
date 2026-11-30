import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

/**
 * Shows the player's information: name, XP, XP needed for the next rank, star rank, steps and day.
 */
public class PlayerInfoPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    /**
     * Builds the player information screen.
     *
     * @param model the game model
     */
    public PlayerInfoPanel(GameModel model) {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(460, 420));
        Player p = model.getPlayer();
        Rank next = p.getRank().next();

        JLabel title = new JLabel("Player Info");
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(Theme.HEADER);
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 10));
        grid.setOpaque(false);
        row(grid, "Player name", p.getName());
        row(grid, "Total XP", String.valueOf(p.getTotalXp()));
        row(grid, "XP needed for the next rank", next == null ? "None (highest rank)" : String.valueOf(p.getXpToNextRank()));
        row(grid, "Star rank", p.getRank().toString());
        row(grid, "Total steps traveled", String.valueOf(p.getTotalSteps()));
        row(grid, "Day number", String.valueOf(model.getDay()));
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(grid, BorderLayout.CENTER);
        JProgressBar bar = new JProgressBar();
        bar.setStringPainted(true);
        bar.setForeground(Theme.ACCENT);
        bar.setBackground(new Color(248, 224, 236));
        // The bar shows progress from this rank's XP threshold to the next one
        if (next == null) {
            bar.setMaximum(1);
            bar.setValue(1);
            bar.setString("MAX RANK");
        } else {
            bar.setMinimum(p.getRank().getXpRequired());
            bar.setMaximum(next.getXpRequired());
            bar.setValue(p.getTotalXp());
            bar.setString(p.getTotalXp() + " / " + next.getXpRequired() + " XP to " + next);
        }
        body.add(bar, BorderLayout.SOUTH);
        add(Theme.card("Courier", body), BorderLayout.CENTER);

        JButton close = Theme.button("Close", Theme.ACCENT, Color.WHITE);
        close.setPreferredSize(new Dimension(120, 38));
        close.addActionListener(e -> Theme.closeWindow(this));
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(close);
        add(south, BorderLayout.SOUTH);
    }

    /**
     * Adds a "label, value" pair.
     *
     * @param panel the panel to add to
     * @param label the name of the fact
     * @param value its value
     */
    private void row(JPanel panel, String label, String value) {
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
