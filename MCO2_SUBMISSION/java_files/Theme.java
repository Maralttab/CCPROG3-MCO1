import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;

/**
 * The look of the game (colors, fonts) and small helpers for building the screens, so that every
 * view has the same style.
 */
public final class Theme {
    public static final Color BACKGROUND = new Color(255, 245, 250);
    public static final Color HEADER = new Color(123, 31, 162);
    public static final Color ACCENT = new Color(236, 64, 122);
    public static final Color CARD_LINE = new Color(206, 147, 216);
    public static final Color TEXT = new Color(66, 66, 66);
    public static final Color GOOD = new Color(46, 125, 50);
    public static final Color BAD = new Color(198, 40, 40);
    public static final Color NEUTRAL = new Color(69, 90, 100);

    /** Prevents instantiation of this utility class. */
    private Theme() {
    }

    /**
     * Creates a font in the game's typeface.
     *
     * @param style the font style (e.g. {@link Font#BOLD})
     * @param size  the size in points
     * @return the font
     */
    public static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    /**
     * Creates a rounded button.
     *
     * @param text      the button text
     * @param fill      the background color
     * @param textColor the text color
     * @return the button
     */
    public static JButton button(String text, Color fill, Color textColor) {
        JButton button = new JButton(text) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Grey when disabled, darker while pressed, lighter on hover
                Color base = isEnabled() ? fill : new Color(232, 232, 232);
                if (isEnabled() && getModel().isPressed()) {
                    base = base.darker();
                } else if (isEnabled() && getModel().isRollover() && !fill.equals(Color.WHITE)) {
                    base = base.brighter();
                }
                g2.setColor(base);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.setColor(!isEnabled() ? new Color(210, 210, 210)
                        : fill.equals(Color.WHITE) ? CARD_LINE : fill.darker());
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
                g2.dispose();
                setForeground(isEnabled() ? textColor : new Color(150, 150, 150));
                super.paintComponent(g);
            }
        };
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setFont(font(Font.BOLD, 14));
        button.setForeground(textColor);
        return button;
    }

    /**
     * Wraps content in a white card with a titled border.
     *
     * @param title   the title of the card
     * @param content the component shown inside the card
     * @return the card panel
     */
    public static JPanel card(String title, Component content) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(CARD_LINE, 2, true), " " + title + " ");
        border.setTitleFont(font(Font.BOLD, 14));
        border.setTitleColor(HEADER);
        card.setBorder(BorderFactory.createCompoundBorder(border, BorderFactory.createEmptyBorder(6, 10, 10, 10)));
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /**
     * Shows a component in a modal dialog and waits until the dialog is closed. The dialog can also be
     * closed with the Escape key.
     *
     * @param owner   the window the dialog belongs to
     * @param title   the dialog title
     * @param content the content of the dialog
     */
    public static void showDialog(Frame owner, String title, JComponent content) {
        JDialog dialog = new JDialog(owner, title, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setContentPane(content);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    /**
     * Closes the window (dialog) that contains a component.
     *
     * @param component a component inside the window to close
     */
    public static void closeWindow(Component component) {
        Window window = SwingUtilities.getWindowAncestor(component);
        if (window != null) {
            window.dispose();
        }
    }
}
