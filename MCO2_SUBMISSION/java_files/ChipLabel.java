import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

/**
 * A label with a rounded, translucent background, used for the small facts in the header.
 */
public class ChipLabel extends JLabel {
    private static final long serialVersionUID = 1L;

    /**
     * Creates an empty chip.
     */
    public ChipLabel() {
        super("", SwingConstants.CENTER);
        setFont(Theme.font(Font.BOLD, 13));
        setForeground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
    }

    /**
     * Draws the rounded background and then the text.
     *
     * @param g the graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(255, 255, 255, 40));
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));
        g2.dispose();
        super.paintComponent(g);
    }
}
