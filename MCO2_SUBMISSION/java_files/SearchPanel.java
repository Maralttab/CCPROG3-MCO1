import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

/**
 * The search screen: the player picks a candy (type and flavor) and sees which reachable factories make it.
 */
public class SearchPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GameModel model;
    private final JComboBox<CandyType> typeBox = new JComboBox<>(CandyType.values());
    private final JComboBox<Flavor> flavorBox = new JComboBox<>(Flavor.values());
    private final JTextArea result = new JTextArea();
    private final JLabel icon = new JLabel();

    /**
     * Builds the search screen.
     *
     * @param model the game model
     */
    public SearchPanel(GameModel model) {
        this.model = model;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(560, 420));

        JLabel title = new JLabel("Search Candies");
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(Theme.HEADER);
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        form.setOpaque(false);
        form.add(new JLabel("Candy:"));
        form.add(typeBox);
        form.add(new JLabel("Flavor:"));
        form.add(flavorBox);
        JButton search = Theme.button("Search", Theme.ACCENT, Color.WHITE);
        search.setPreferredSize(new Dimension(110, 34));
        form.add(search);
        typeBox.addActionListener(e -> flavorBox.setEnabled(((CandyType) typeBox.getSelectedItem()).hasFlavors()));
        search.addActionListener(e -> search());

        result.setEditable(false);
        result.setOpaque(false);
        result.setFont(Theme.font(Font.PLAIN, 15));
        result.setLineWrap(true);
        result.setWrapStyleWord(true);
        result.setText("Choose a candy and press Search to see which factories make it.");
        JPanel resultBox = new JPanel(new BorderLayout(12, 0));
        resultBox.setOpaque(false);
        resultBox.add(icon, BorderLayout.WEST);
        resultBox.add(result, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(form, BorderLayout.NORTH);
        center.add(Theme.card("Result", resultBox), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton close = Theme.button("Close", new Color(236, 239, 241), Theme.NEUTRAL);
        close.setPreferredSize(new Dimension(120, 38));
        close.addActionListener(e -> Theme.closeWindow(this));
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(close);
        add(south, BorderLayout.SOUTH);
    }

    /**
     * Looks up the chosen candy and shows which reachable factories make it.
     */
    private void search() {
        CandyType type = (CandyType) typeBox.getSelectedItem();
        // Candy Corn and Candy Cane have no flavor, so only flavored types use the flavor box
        Candy wanted = type.hasFlavors() ? new Candy(type, (Flavor) flavorBox.getSelectedItem()) : Candy.plain(type);
        icon.setIcon(CandyIcon.of(wanted, 56));
        List<Factory> found = model.findFactories(wanted);
        if (found.isEmpty()) {
            result.setForeground(Theme.BAD);
            result.setText("No factory you can reach produces " + wanted + " yet.");
            return;
        }
        StringBuilder sb = new StringBuilder(wanted + " can be found in:");
        for (Factory f : found) {
            sb.append("\n  - ").append(f.getName()).append(" at ")
                    .append(model.getWorld().describeLocation(f.getX(), f.getY()));
        }
        result.setForeground(Theme.GOOD);
        result.setText(sb.toString());
    }
}
