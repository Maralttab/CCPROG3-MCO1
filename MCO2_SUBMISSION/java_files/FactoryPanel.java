import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

/**
 * The factory screen: the candy production grid where the player selects and picks up candies, with
 * the inventory, a legend and the actions. It only shows the model and passes the player's choices on
 * to the controller.
 */
public class FactoryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GameController controller;
    private final transient GameModel model;
    private final transient Factory factory;
    private final JPanel gridHolder = new JPanel();
    private final List<CandyTile> tiles = new ArrayList<>();
    private final JLabel selectedLabel = new JLabel();
    private final JLabel message = new JLabel(" ");
    private final JLabel usedLabel = new JLabel();
    private final JProgressBar usedBar = new JProgressBar();
    private final JPanel inventoryRows = new JPanel();
    private final JButton pickButton = Theme.button("Pick Up Selected", Theme.ACCENT, Color.WHITE);
    private final JComboBox<Candy> candyChoice = new JComboBox<>();

    /**
     * Builds the factory screen.
     *
     * @param controller the controller that handles picking up candy
     * @param model      the game model
     * @param factory    the factory the player entered
     */
    public FactoryPanel(GameController controller, GameModel model, Factory factory) {
        this.controller = controller;
        this.model = model;
        this.factory = factory;
        setLayout(new BorderLayout(14, 12));
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(1080, 740));

        add(buildHeader(), BorderLayout.NORTH);
        // The grid is rebuilt from the factory every time candies are picked up
        gridHolder.setOpaque(false);
        JPanel gridCard = Theme.card("Candy Production Grid (" + factory.getActiveSize() + "x"
                + factory.getActiveSize() + ")", gridHolder);
        JPanel middle = new JPanel(new BorderLayout(14, 0));
        middle.setOpaque(false);
        middle.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        middle.add(gridCard, BorderLayout.CENTER);
        middle.add(buildSide(), BorderLayout.EAST);
        add(middle, BorderLayout.CENTER);

        message.setFont(Theme.font(Font.BOLD, 13));
        message.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));
        add(message, BorderLayout.SOUTH);
        showMessage("Select candies in the grid, then press Pick Up Selected. Candies you leave behind stay here until the next day.",
                FeedbackType.INFO);

        rebuildGrid();
        refreshInventory();
    }

    /**
     * Builds the title bar with the factory name and the player's information.
     *
     * @return the header
     */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.HEADER);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(factory.getName().toUpperCase());
        title.setFont(Theme.font(Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(model.getWorld().describeLocation(factory.getX(), factory.getY()));
        sub.setFont(Theme.font(Font.PLAIN, 14));
        sub.setForeground(new Color(243, 229, 245));
        titles.add(title);
        titles.add(sub);
        header.add(titles, BorderLayout.WEST);
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        chips.setOpaque(false);
        for (String text : new String[] {"Player: " + model.getPlayer().getName(), "Day " + model.getDay(),
            model.getPlayer().getRank() + " courier"}) {
            ChipLabel chip = new ChipLabel();
            chip.setText(text);
            chips.add(chip);
        }
        header.add(chips, BorderLayout.EAST);
        return header;
    }

    /**
     * Builds the right-hand column: inventory, legend and actions.
     *
     * @return the side panel
     */
    private JPanel buildSide() {
        JPanel side = new JPanel();
        side.setOpaque(false);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(320, 0));

        JPanel inv = new JPanel();
        inv.setOpaque(false);
        inv.setLayout(new BoxLayout(inv, BoxLayout.Y_AXIS));
        usedLabel.setFont(Theme.font(Font.BOLD, 14));
        usedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usedBar.setForeground(Theme.ACCENT);
        usedBar.setBackground(new Color(248, 224, 236));
        usedBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        usedBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        inventoryRows.setOpaque(false);
        inventoryRows.setLayout(new BoxLayout(inventoryRows, BoxLayout.Y_AXIS));
        inventoryRows.setAlignmentX(Component.LEFT_ALIGNMENT);
        inv.add(usedLabel);
        inv.add(Box.createVerticalStrut(6));
        inv.add(usedBar);
        inv.add(Box.createVerticalStrut(6));
        JScrollPane rows = new JScrollPane(inventoryRows);
        rows.setBorder(null);
        rows.setOpaque(false);
        rows.getViewport().setOpaque(false);
        rows.setPreferredSize(new Dimension(260, 96));
        rows.setAlignmentX(Component.LEFT_ALIGNMENT);
        inv.add(rows);
        side.add(Theme.card("Your Inventory", inv));
        side.add(Box.createVerticalStrut(10));

        // Legend: every candy this factory can make (also the choices for "select all of this candy")
        JPanel legend = new JPanel();
        legend.setBackground(Color.WHITE);
        legend.setLayout(new BoxLayout(legend, BoxLayout.Y_AXIS));
        for (Candy c : factory.getProducedCandies()) {
            JLabel l = new JLabel(c + " (" + c.getCode() + ")", CandyIcon.of(c, 22), SwingConstants.LEFT);
            l.setFont(Theme.font(Font.PLAIN, 12));
            l.setIconTextGap(8);
            l.setAlignmentX(Component.LEFT_ALIGNMENT);
            legend.add(l);
            candyChoice.addItem(c);
        }
        JScrollPane legendScroll = new JScrollPane(legend);
        legendScroll.setBorder(null);
        legendScroll.setPreferredSize(new Dimension(260, 150));
        side.add(Theme.card("Candies made here", legendScroll));
        side.add(Box.createVerticalStrut(10));

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        selectedLabel.setFont(Theme.font(Font.BOLD, 14));
        selectedLabel.setForeground(Theme.HEADER);
        selectedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(selectedLabel);
        actions.add(Box.createVerticalStrut(8));
        pickButton.addActionListener(e -> pickSelected());
        actions.add(full(pickButton));
        actions.add(Box.createVerticalStrut(8));
        candyChoice.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        candyChoice.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(candyChoice);
        actions.add(Box.createVerticalStrut(4));
        JButton ofKind = Theme.button("Select All of This Candy", Color.WHITE, Theme.HEADER);
        ofKind.addActionListener(e -> selectWhere(candyChoice.getSelectedItem()));
        actions.add(full(ofKind));
        actions.add(Box.createVerticalStrut(6));
        JButton all = Theme.button("Select All Candies", Color.WHITE, Theme.HEADER);
        all.addActionListener(e -> selectWhere(null));
        actions.add(full(all));
        actions.add(Box.createVerticalStrut(6));
        JButton clear = Theme.button("Clear Selection", Color.WHITE, Theme.HEADER);
        clear.addActionListener(e -> {
            for (CandyTile t : tiles) {
                t.setSelected(false);
            }
            updateSelected();
        });
        actions.add(full(clear));
        actions.add(Box.createVerticalStrut(6));
        JButton exit = Theme.button("Exit Factory", new Color(236, 239, 241), Theme.NEUTRAL);
        exit.addActionListener(e -> Theme.closeWindow(this));
        actions.add(full(exit));
        side.add(Theme.card("Actions", actions));
        side.add(Box.createVerticalGlue());
        return side;
    }

    /**
     * Makes a button fill the width of its column.
     *
     * @param b the button
     * @return the same button
     */
    private JButton full(JButton b) {
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.setPreferredSize(new Dimension(260, 36));
        return b;
    }

    /**
     * Rebuilds the grid of tiles from the factory's current state.
     */
    private void rebuildGrid() {
        gridHolder.removeAll();
        tiles.clear();
        int n = factory.getActiveSize();
        // Smaller tiles for bigger grids so that a 10x10 grid still fits on the screen
        int px = switch (n) {
            case 6 -> 76;
            case 7 -> 70;
            case 8 -> 64;
            case 9 -> 56;
            default -> 50;
        };
        gridHolder.setLayout(new GridLayout(n + 1, n + 1, 5, 5));
        gridHolder.add(new JLabel(""));
        for (int c = 1; c <= n; c++) {
            gridHolder.add(numberLabel(c));
        }
        for (int r = 1; r <= n; r++) {
            gridHolder.add(numberLabel(r));
            for (int c = 1; c <= n; c++) {
                CandyTile tile = new CandyTile(factory.getCandyAt(r, c), r, c, px);
                tile.addActionListener(e -> updateSelected());
                tiles.add(tile);
                gridHolder.add(tile);
            }
        }
        updateSelected();
        gridHolder.revalidate();
        gridHolder.repaint();
    }

    /**
     * Creates a row or column number label.
     *
     * @param number the number
     * @return the label
     */
    private JLabel numberLabel(int number) {
        JLabel label = new JLabel(String.valueOf(number), SwingConstants.CENTER);
        label.setFont(Theme.font(Font.BOLD, 13));
        label.setForeground(Theme.HEADER);
        return label;
    }

    /**
     * Selects the tiles holding a given candy, or all candies.
     *
     * @param candy the candy to select, or null to select every candy in the grid
     */
    private void selectWhere(Object candy) {
        for (CandyTile t : tiles) {
            t.setSelected(t.isFilled() && (candy == null || t.candy.equals(candy)));
        }
        updateSelected();
    }

    /**
     * Updates the number of selected tiles shown on the screen.
     */
    private void updateSelected() {
        int count = 0;
        for (CandyTile t : tiles) {
            if (t.isSelected()) {
                count++;
            }
        }
        selectedLabel.setText("Selected tiles: " + count);
        pickButton.setText(count == 0 ? "Pick Up Selected" : "Pick Up Selected (" + count + ")");
    }

    /**
     * Sends the selected tiles to the controller to be picked up, then refreshes the screen.
     */
    private void pickSelected() {
        // Collect the (row, column) of every selected tile
        List<int[]> chosen = new ArrayList<>();
        for (CandyTile t : tiles) {
            if (t.isSelected()) {
                chosen.add(new int[] {t.row, t.col});
            }
        }
        if (chosen.isEmpty()) {
            showMessage("Select at least one candy in the grid first.", FeedbackType.ERROR);
            return;
        }
        // The controller asks the model to do the picking; this screen only shows the outcome
        PickSummary summary = controller.pickUp(factory, chosen);
        boolean problem = summary.getPicked().isEmpty() || summary.isStoppedByFullInventory();
        showMessage(summary.describe(), problem ? FeedbackType.ERROR : FeedbackType.SUCCESS);
        rebuildGrid();
        refreshInventory();
    }

    /**
     * Updates the inventory card (slots used and the candies carried).
     */
    private void refreshInventory() {
        Inventory inv = model.getPlayer().getInventory();
        usedLabel.setText(inv.getUsedSlots() + " / " + inv.getCapacity() + " slots used");
        usedBar.setMinimum(0);
        usedBar.setMaximum(inv.getCapacity());
        usedBar.setValue(inv.getUsedSlots());
        inventoryRows.removeAll();
        // Group the carried candies by kind so that the list stays short
        Map<Candy, Integer> counts = new TreeMap<>();
        for (Candy c : inv.getCandies()) {
            counts.merge(c, 1, Integer::sum);
        }
        if (counts.isEmpty()) {
            JLabel empty = new JLabel("Your inventory is empty.");
            empty.setFont(Theme.font(Font.ITALIC, 12));
            empty.setForeground(Color.GRAY);
            inventoryRows.add(empty);
        }
        for (Map.Entry<Candy, Integer> e : counts.entrySet()) {
            JLabel row = new JLabel(e.getValue() + " x " + e.getKey(), CandyIcon.of(e.getKey(), 22), SwingConstants.LEFT);
            row.setFont(Theme.font(Font.PLAIN, 12));
            row.setIconTextGap(8);
            inventoryRows.add(row);
        }
        inventoryRows.revalidate();
        inventoryRows.repaint();
    }

    /**
     * Shows feedback at the bottom of the screen.
     *
     * @param text the message
     * @param type the kind of message (decides the color)
     */
    private void showMessage(String text, FeedbackType type) {
        message.setText(text);
        message.setForeground(type == FeedbackType.SUCCESS ? Theme.GOOD : type == FeedbackType.ERROR ? Theme.BAD
                : Theme.NEUTRAL);
    }

    /**
     * One slot of the grid: a candy that can be selected, or a vacant slot.
     */
    private static class CandyTile extends JToggleButton {
        private static final long serialVersionUID = 1L;
        private final transient Candy candy;
        private final int row;
        private final int col;

        /**
         * Creates a tile.
         *
         * @param candy the candy in the slot, or null for a vacant slot
         * @param row   the row of the slot (starting at 1)
         * @param col   the column of the slot (starting at 1)
         * @param px    the size of the tile in pixels
         */
        CandyTile(Candy candy, int row, int col, int px) {
            super(candy == null ? "--" : candy.getCode(), candy == null ? null : CandyIcon.of(candy, (int) (px * 0.55)));
            this.candy = candy;
            this.row = row;
            this.col = col;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setMargin(new java.awt.Insets(0, 0, 0, 0));
            setFont(Theme.font(Font.BOLD, px >= 64 ? 11 : 9));
            setHorizontalTextPosition(SwingConstants.CENTER);
            setVerticalTextPosition(SwingConstants.BOTTOM);
            setForeground(candy == null ? new Color(176, 176, 176) : Theme.TEXT);
            setEnabled(candy != null);
            setPreferredSize(new Dimension(px, px));
            setToolTipText(candy == null ? "Vacant until the next day" : candy + " (row " + row + ", column " + col + ")");
        }

        /** @return true if the slot holds a candy */
        boolean isFilled() {
            return candy != null;
        }

        /**
         * Draws the tile background (highlighted when selected) and then the candy.
         *
         * @param g the graphics context
         */
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D.Double box = new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
            if (candy == null) {
                g2.setColor(new Color(240, 240, 240));
                g2.fill(box);
            } else if (isSelected()) {
                g2.setColor(new Color(252, 228, 236));
                g2.fill(box);
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(3f));
                g2.draw(box);
            } else {
                g2.setColor(new Color(250, 245, 252));
                g2.fill(box);
                g2.setColor(Theme.CARD_LINE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(box);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
