import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;

/**
 * The main game screen: the world map, the courier's information, the movement controls, the menu
 * and a feedback bar. It listens to the model and redraws itself when the model changes.
 */
public class GameView extends JPanel implements GameListener {
    private static final long serialVersionUID = 1L;

    private final transient GameController controller;
    private final transient GameModel model;
    private final WorldView worldView;
    private final JLabel playerChip = new ChipLabel();
    private final JLabel dayChip = new ChipLabel();
    private final JLabel rankChip = new ChipLabel();
    private final JLabel mapCaption = new JLabel();
    private final JLabel xpLabel = new JLabel();
    private final JProgressBar xpBar = new JProgressBar();
    private final JLabel stepsLabel = new JLabel();
    private final JLabel candiesLabel = new JLabel();
    private final JProgressBar candyBar = new JProgressBar();
    private final JLabel feedback = new JLabel(" ");
    private final JPanel feedbackBar = new JPanel(new BorderLayout());
    private final List<ArrowButton> arrows = new ArrayList<>();

    /**
     * Builds the game screen and registers it with the model.
     *
     * @param controller the controller that handles the player's actions
     * @param model      the game model
     */
    public GameView(GameController controller, GameModel model) {
        this.controller = controller;
        this.model = model;
        this.worldView = new WorldView(model);
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setPreferredSize(new Dimension(1180, 780));

        add(buildHeader(), BorderLayout.NORTH);
        JPanel middle = new JPanel(new BorderLayout(14, 14));
        middle.setOpaque(false);
        middle.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        middle.add(buildMapCard(), BorderLayout.CENTER);
        middle.add(buildSide(), BorderLayout.EAST);
        add(middle, BorderLayout.CENTER);
        add(buildFeedbackBar(), BorderLayout.SOUTH);

        installKeys();
        model.addListener(this);
        modelChanged();
    }

    /**
     * Builds the title bar with the player, day and rank.
     *
     * @return the header panel
     */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel title = new JLabel("CANDY COURIER");
        title.setFont(Theme.font(Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        chips.setOpaque(false);
        for (JLabel chip : new JLabel[] {playerChip, dayChip, rankChip}) {
            chips.add(chip);
        }
        header.add(chips, BorderLayout.EAST);
        return header;
    }

    /**
     * Builds the card around the world map.
     *
     * @return the card
     */
    private JPanel buildMapCard() {
        JPanel inner = new JPanel(new BorderLayout(0, 6));
        inner.setOpaque(false);
        mapCaption.setFont(Theme.font(Font.PLAIN, 12));
        mapCaption.setForeground(Color.GRAY);
        inner.add(mapCaption, BorderLayout.NORTH);
        inner.add(worldView, BorderLayout.CENTER);
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
        legend.setOpaque(false);
        String[] items = {"Yellow token = you", "Purple house = home", "Orange = factory", "Pink house = order pending",
            "Green house = delivered"};
        for (String item : items) {
            JLabel l = new JLabel(item);
            l.setFont(Theme.font(Font.PLAIN, 12));
            l.setForeground(Theme.TEXT);
            legend.add(l);
        }
        inner.add(legend, BorderLayout.SOUTH);
        return Theme.card("World Map", inner);
    }

    /**
     * Builds the right-hand column with the courier info, controls and menu.
     *
     * @return the side panel
     */
    private JPanel buildSide() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(300, 0));

        // Card 1: the courier's XP, carried candies and steps
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        for (JLabel l : new JLabel[] {xpLabel, stepsLabel, candiesLabel}) {
            l.setFont(Theme.font(Font.PLAIN, 13));
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        xpBar.setStringPainted(true);
        xpBar.setForeground(Theme.ACCENT);
        xpBar.setBackground(new Color(248, 224, 236));
        xpBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        xpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        candyBar.setForeground(Theme.HEADER);
        candyBar.setBackground(new Color(237, 231, 246));
        candyBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        candyBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        info.add(xpLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(xpBar);
        info.add(Box.createVerticalStrut(8));
        info.add(candiesLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(candyBar);
        info.add(Box.createVerticalStrut(8));
        info.add(stepsLabel);
        side.add(Theme.card("Courier", info));
        side.add(Box.createVerticalStrut(10));

        // Card 2: the travel pad (eight arrows around the Enter button)
        JPanel pad = new JPanel(new GridLayout(3, 3, 6, 6));
        pad.setOpaque(false);
        Direction[][] layout = {
            {Direction.UP_LEFT, Direction.UP, Direction.UP_RIGHT},
            {Direction.LEFT, null, Direction.RIGHT},
            {Direction.DOWN_LEFT, Direction.DOWN, Direction.DOWN_RIGHT}};
        for (Direction[] row : layout) {
            for (Direction d : row) {
                if (d == null) {
                    JButton enter = Theme.button("Enter", Theme.ACCENT, Color.WHITE);
                    enter.setToolTipText("Visit the building on this tile (Enter)");
                    enter.addActionListener(e -> controller.interact());
                    pad.add(enter);
                } else {
                    ArrowButton b = new ArrowButton(d);
                    b.addActionListener(e -> controller.move(d));
                    arrows.add(b);
                    pad.add(b);
                }
            }
        }
        side.add(Theme.card("Travel (arrow keys also work)", pad));
        side.add(Box.createVerticalStrut(10));

        // Card 3: the menu buttons
        JPanel menu = new JPanel(new GridLayout(5, 1, 0, 8));
        menu.setOpaque(false);
        menu.add(menuButton("Search Candies", Color.WHITE, Theme.HEADER, e -> controller.openSearch()));
        menu.add(menuButton("View Orders", Color.WHITE, Theme.HEADER, e -> controller.openOrders()));
        menu.add(menuButton("View Inventory", Color.WHITE, Theme.HEADER, e -> controller.openInventory()));
        menu.add(menuButton("View Player Info", Color.WHITE, Theme.HEADER, e -> controller.openPlayerInfo()));
        menu.add(menuButton("Quit Game", new Color(236, 239, 241), Theme.BAD, e -> controller.quitGame()));
        side.add(Theme.card("Menu", menu));
        side.add(Box.createVerticalGlue());
        return side;
    }

    /**
     * Creates a menu button.
     *
     * @param text      the text
     * @param fill      the background color
     * @param textColor the text color
     * @param action    what happens when the button is pressed
     * @return the button
     */
    private JButton menuButton(String text, Color fill, Color textColor, java.awt.event.ActionListener action) {
        JButton b = Theme.button(text, fill, textColor);
        b.addActionListener(action);
        return b;
    }

    /**
     * Builds the feedback bar at the bottom.
     *
     * @return the bar
     */
    private JPanel buildFeedbackBar() {
        feedback.setFont(Theme.font(Font.BOLD, 14));
        feedbackBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        feedbackBar.add(feedback, BorderLayout.CENTER);
        setFeedback("Use the arrow keys or the Travel buttons to move.", FeedbackType.INFO);
        return feedbackBar;
    }

    /**
     * Connects the keyboard: arrow keys move, Q/E/Z/C move diagonally and Enter visits a building.
     */
    private void installKeys() {
        bind(KeyEvent.VK_UP, Direction.UP);
        bind(KeyEvent.VK_DOWN, Direction.DOWN);
        bind(KeyEvent.VK_LEFT, Direction.LEFT);
        bind(KeyEvent.VK_RIGHT, Direction.RIGHT);
        bind(KeyEvent.VK_Q, Direction.UP_LEFT);
        bind(KeyEvent.VK_E, Direction.UP_RIGHT);
        bind(KeyEvent.VK_Z, Direction.DOWN_LEFT);
        bind(KeyEvent.VK_C, Direction.DOWN_RIGHT);
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "interact");
        getActionMap().put("interact", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.interact();
            }
        });
    }

    /**
     * Binds a key to a move.
     *
     * @param keyCode   the key
     * @param direction the direction to move in
     */
    private void bind(int keyCode, Direction direction) {
        // One key binding per direction, active whenever the window has focus
        String name = "move" + direction;
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyCode, 0), name);
        getActionMap().put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                controller.move(direction);
            }
        });
    }

    /**
     * Shows a feedback message at the bottom of the screen.
     *
     * @param text the message
     * @param type the kind of message (decides the color)
     */
    public void setFeedback(String text, FeedbackType type) {
        feedback.setText(text);
        switch (type) {
            case SUCCESS -> {
                feedbackBar.setBackground(new Color(232, 245, 233));
                feedback.setForeground(Theme.GOOD);
            }
            case ERROR -> {
                feedbackBar.setBackground(new Color(255, 235, 238));
                feedback.setForeground(Theme.BAD);
            }
            default -> {
                feedbackBar.setBackground(new Color(237, 231, 246));
                feedback.setForeground(Theme.HEADER);
            }
        }
        feedbackBar.repaint();
    }

    /**
     * Updates everything the screen shows after the model changed.
     */
    @Override
    public void modelChanged() {
        Player p = model.getPlayer();
        Rank rank = p.getRank();
        playerChip.setText("Player: " + p.getName());
        dayChip.setText("Day " + model.getDay());
        rankChip.setText(rank + " courier");
        int n = rank.getWorldSize();
        mapCaption.setText("World " + n + "x" + n + " - rows and columns start at 0. You are at "
                + model.getWorld().describeLocation(p.getX(), p.getY()) + ".");

        // XP bar: progress from this rank's threshold to the next rank's threshold
        Rank next = rank.next();
        if (next == null) {
            xpBar.setMinimum(0);
            xpBar.setMaximum(1);
            xpBar.setValue(1);
            xpBar.setString("MAX RANK");
            xpLabel.setText("Total XP: " + p.getTotalXp());
        } else {
            xpBar.setMinimum(rank.getXpRequired());
            xpBar.setMaximum(next.getXpRequired());
            xpBar.setValue(p.getTotalXp());
            xpBar.setString(p.getTotalXp() + " / " + next.getXpRequired() + " XP");
            xpLabel.setText("Rank " + rank + "  -  " + p.getXpToNextRank() + " XP to " + next);
        }
        Inventory inv = p.getInventory();
        candyBar.setMinimum(0);
        candyBar.setMaximum(inv.getCapacity());
        candyBar.setValue(inv.getUsedSlots());
        candiesLabel.setText("Candies carried: " + inv.getUsedSlots() + " / " + inv.getCapacity());
        stepsLabel.setText("Steps traveled: " + p.getTotalSteps());

        // Diagonal arrows are only enabled from 3-star
        for (ArrowButton b : arrows) {
            boolean allowed = !b.getDirection().isDiagonal() || rank.isDiagonalAllowed();
            b.setEnabled(allowed);
            b.setToolTipText(allowed ? "Move " + b.getDirection() : "Diagonal moves unlock at 3-star");
        }
        worldView.repaint();
        repaint();
    }

    /**
     * Gives the map the keyboard focus so the arrow keys work right away.
     */
    public void focusMap() {
        requestFocusInWindow();
    }
}
