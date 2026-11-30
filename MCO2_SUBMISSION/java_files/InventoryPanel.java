import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

/**
 * The inventory screen: the candies the player carries, one per slot, with the option to discard
 * one or several of them.
 */
public class InventoryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GameController controller;
    private final transient GameModel model;
    private final DefaultListModel<Candy> items = new DefaultListModel<>();
    private final JList<Candy> list = new JList<>(items);
    private final JLabel header = new JLabel();
    private final JLabel message = new JLabel(" ");
    private final JButton discard = Theme.button("Discard Selected", Theme.ACCENT, Color.WHITE);

    /**
     * Builds the inventory screen.
     *
     * @param controller the controller that handles discarding
     * @param model      the game model
     */
    public InventoryPanel(GameController controller, GameModel model) {
        this.controller = controller;
        this.model = model;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(520, 600));

        header.setFont(Theme.font(Font.BOLD, 22));
        header.setForeground(Theme.HEADER);
        add(header, BorderLayout.NORTH);

        list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        list.setFixedCellHeight(40);
        list.setCellRenderer(new SlotRenderer());
        list.addListSelectionListener(e -> updateButtons());
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_LINE, 1));
        JPanel center = new JPanel(new BorderLayout(0, 6));
        center.setOpaque(false);
        center.add(scroll, BorderLayout.CENTER);
        JLabel tip = new JLabel("Hold Ctrl or Shift to select several candies.");
        tip.setFont(Theme.font(Font.ITALIC, 12));
        tip.setForeground(Color.GRAY);
        center.add(tip, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        message.setFont(Theme.font(Font.BOLD, 13));
        JButton all = Theme.button("Select All", Color.WHITE, Theme.HEADER);
        JButton close = Theme.button("Close", new Color(236, 239, 241), Theme.NEUTRAL);
        all.addActionListener(e -> list.setSelectionInterval(0, Math.max(0, items.size() - 1)));
        discard.addActionListener(e -> discardSelected());
        close.addActionListener(e -> Theme.closeWindow(this));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        for (JButton b : new JButton[] {discard, all, close}) {
            b.setPreferredSize(new Dimension(150, 38));
            buttons.add(b);
        }
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.add(message, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        refresh();
    }

    /**
     * Reloads the list from the player's inventory.
     */
    private void refresh() {
        Inventory inv = model.getPlayer().getInventory();
        items.clear();
        for (Candy c : inv.getCandies()) {
            items.addElement(c);
        }
        header.setText("Inventory (" + inv.getUsedSlots() + " / " + inv.getCapacity() + " slots used)");
        if (items.isEmpty()) {
            message.setText("Your inventory is empty.");
            message.setForeground(Color.GRAY);
        }
        updateButtons();
    }

    /**
     * Enables the discard button only while something is selected.
     */
    private void updateButtons() {
        discard.setEnabled(!list.isSelectionEmpty());
    }

    /**
     * Sends the selected slots to the controller to be discarded.
     */
    private void discardSelected() {
        List<Integer> slots = new ArrayList<>();
        // The list is 0-based but the model's slot numbers start at 1
        for (int index : list.getSelectedIndices()) {
            slots.add(index + 1);
        }
        List<Candy> removed = controller.discard(slots);
        refresh();
        message.setText(removed.isEmpty() ? "Nothing was discarded." : "You discarded " + removed.size()
                + (removed.size() == 1 ? " candy: " : " candies: ") + removed);
        message.setForeground(removed.isEmpty() ? Theme.BAD : Theme.GOOD);
    }

    /**
     * Draws one slot: its number, the candy picture and the candy's name.
     */
    private static class SlotRenderer extends JLabel implements ListCellRenderer<Candy> {
        private static final long serialVersionUID = 1L;

        /**
         * Creates the renderer.
         */
        SlotRenderer() {
            setOpaque(true);
            setFont(Theme.font(Font.PLAIN, 15));
            setIconTextGap(12);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 12));
        }

        /**
         * Prepares the label for one slot.
         *
         * @param list     the list
         * @param value    the candy in the slot
         * @param index    the 0-based position
         * @param selected whether the slot is selected
         * @param focus    whether the slot has focus
         * @return this renderer
         */
        @Override
        public Component getListCellRendererComponent(JList<? extends Candy> list, Candy value, int index,
                                                      boolean selected, boolean focus) {
            setText((index + 1) + ".  " + value);
            setIcon(CandyIcon.of(value, 28));
            setBackground(selected ? new Color(252, 228, 236) : index % 2 == 0 ? Color.WHITE : new Color(250, 245, 252));
            setForeground(Theme.TEXT);
            return this;
        }
    }
}
