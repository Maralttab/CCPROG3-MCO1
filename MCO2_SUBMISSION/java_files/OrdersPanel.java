import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/**
 * Lists the orders of every house the player can reach: location, candies, XP reward and status.
 */
public class OrdersPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"House", "Location", "Order", "XP", "Status"};
    private static final int[] WIDTHS = {90, 150, 520, 60, 100};

    /**
     * Builds the orders screen.
     *
     * @param model the game model
     */
    public OrdersPanel(GameModel model) {
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(1000, 520));

        JLabel title = new JLabel("Orders of the houses you can reach");
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(Theme.HEADER);
        add(title, BorderLayout.NORTH);

        DefaultTableModel data = new DefaultTableModel(COLUMNS, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // Only the houses the player can reach are listed
        for (House h : model.getVisibleHouses()) {
            data.addRow(new Object[] {h.getName(), model.getWorld().describeLocation(h.getX(), h.getY()),
                h.getOrder().describe(), h.getOrder().getXpReward(), h.isDelivered() ? "Delivered" : "Pending"});
        }
        JTable table = new JTable(data);
        table.setFont(Theme.font(Font.PLAIN, 14));
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(237, 231, 246));
        table.getTableHeader().setForeground(Theme.HEADER);
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        for (int c = 0; c < COLUMNS.length; c++) {
            table.getColumnModel().getColumn(c).setPreferredWidth(WIDTHS[c]);
        }
        WrapRenderer wrap = new WrapRenderer();
        table.getColumnModel().getColumn(2).setCellRenderer(wrap);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 245, 252));
                if (column == 4) {
                    boolean done = "Delivered".equals(value);
                    setForeground(done ? Theme.GOOD : Theme.ACCENT);
                    setFont(Theme.font(Font.BOLD, 14));
                } else {
                    setForeground(Theme.TEXT);
                }
                return this;
            }
        };
        for (int c : new int[] {0, 1, 3, 4}) {
            table.getColumnModel().getColumn(c).setCellRenderer(center);
        }
        // Make each row tall enough for its wrapped order text
        for (int row = 0; row < table.getRowCount(); row++) {
            wrap.setSize(WIDTHS[2], Short.MAX_VALUE);
            wrap.setText(String.valueOf(table.getValueAt(row, 2)));
            table.setRowHeight(row, Math.max(36, wrap.getPreferredSize().height + 10));
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_LINE, 1));
        add(scroll, BorderLayout.CENTER);

        JButton close = Theme.button("Close", Theme.ACCENT, Color.WHITE);
        close.setPreferredSize(new Dimension(120, 38));
        close.addActionListener(e -> Theme.closeWindow(this));
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(close);
        add(south, BorderLayout.SOUTH);
    }

    /**
     * Draws a long order on several lines inside its table cell.
     */
    private static class WrapRenderer extends JTextArea implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        /**
         * Creates the renderer.
         */
        WrapRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setFont(Theme.font(Font.PLAIN, 14));
            setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        }

        /**
         * Prepares the text area for one cell.
         *
         * @param table      the table
         * @param value      the cell value
         * @param isSelected whether the cell is selected
         * @param hasFocus   whether the cell has focus
         * @param row        the row
         * @param column     the column
         * @return this renderer
         */
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setText(String.valueOf(value));
            setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 245, 252));
            setForeground(Theme.TEXT);
            setSize(table.getColumnModel().getColumn(column).getWidth(), Short.MAX_VALUE);
            return this;
        }
    }
}
