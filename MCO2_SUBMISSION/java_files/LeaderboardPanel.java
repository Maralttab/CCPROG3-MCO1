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
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Shows the leaderboard as a table: rank, name, star rank, days spent and total steps.
 */
public class LeaderboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"Rank", "Name", "Star Rank", "Days Spent", "Total Steps"};

    /**
     * Builds the table.
     *
     * @param board          the leaderboard to show
     * @param highlightIndex the position of the row to highlight (the player just recorded), or -1
     */
    public LeaderboardPanel(Leaderboard board, int highlightIndex) {
        setLayout(new BorderLayout(0, 8));
        setOpaque(false);
        DefaultTableModel data = new DefaultTableModel(COLUMNS, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        // One table row per entry, using the shared rank number for ties
        for (int i = 0; i < board.getEntries().size(); i++) {
            LeaderboardEntry e = board.getEntries().get(i);
            data.addRow(new Object[] {board.getRankAt(i), e.getName(), e.getStars() + "-star", e.getDays(), e.getSteps()});
        }
        JTable table = new JTable(data);
        table.setRowHeight(30);
        table.setFont(Theme.font(Font.PLAIN, 14));
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(237, 231, 246));
        table.getTableHeader().setForeground(Theme.HEADER);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setHorizontalAlignment(column == 1 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setBackground(row == highlightIndex ? new Color(252, 228, 236) : row % 2 == 0 ? Color.WHITE
                        : new Color(250, 245, 252));
                setFont(Theme.font(row == highlightIndex ? Font.BOLD : Font.PLAIN, 14));
                return this;
            }
        };
        for (int c = 0; c < COLUMNS.length; c++) {
            table.getColumnModel().getColumn(c).setCellRenderer(renderer);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(240);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_LINE, 1));
        add(scroll, BorderLayout.CENTER);
        if (board.getEntries().isEmpty()) {
            JLabel empty = new JLabel("No players yet. Finish or quit a game to appear here!", SwingConstants.CENTER);
            empty.setFont(Theme.font(Font.ITALIC, 13));
            empty.setForeground(Color.GRAY);
            add(empty, BorderLayout.SOUTH);
        }
    }

    /**
     * Builds the leaderboard with a title and a Close button, for showing in a dialog.
     *
     * @param board the leaderboard to show
     * @return the panel
     */
    public static JPanel dialogContent(Leaderboard board) {
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel title = new JLabel("Leaderboard", SwingConstants.LEFT);
        title.setFont(Theme.font(Font.BOLD, 22));
        title.setForeground(Theme.HEADER);
        root.add(title, BorderLayout.NORTH);
        root.add(new LeaderboardPanel(board, -1), BorderLayout.CENTER);
        JButton close = Theme.button("Close", Theme.ACCENT, Color.WHITE);
        close.setPreferredSize(new Dimension(120, 38));
        close.addActionListener(e -> Theme.closeWindow(root));
        JPanel south = new JPanel();
        south.setOpaque(false);
        south.add(close);
        root.add(south, BorderLayout.SOUTH);
        root.setPreferredSize(new Dimension(620, 480));
        return root;
    }
}
