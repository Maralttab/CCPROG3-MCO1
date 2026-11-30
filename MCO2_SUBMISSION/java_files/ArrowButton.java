import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;

/**
 * A button that shows an arrow for one {@link Direction}; it is drawn in code so no image is needed.
 */
public class ArrowButton extends JButton {
    private static final long serialVersionUID = 1L;
    private final transient Direction direction;

    /**
     * Creates an arrow button.
     *
     * @param direction the direction the button moves the player in
     */
    public ArrowButton(Direction direction) {
        this.direction = direction;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setPreferredSize(new Dimension(52, 46));
        setToolTipText("Move " + direction);
    }

    /** @return the direction of this button */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Draws the button background and the arrow.
     *
     * @param g the graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color fill = !isEnabled() ? new Color(236, 236, 236)
                : getModel().isPressed() ? new Color(244, 143, 177)
                : getModel().isRollover() ? new Color(252, 228, 236) : Color.WHITE;
        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 14, 14));
        g2.setColor(isEnabled() ? Theme.CARD_LINE : new Color(214, 214, 214));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 14, 14));

        // Every direction is the same arrow rotated by a different angle
        double angle = switch (direction) {
            case UP -> 0;
            case UP_RIGHT -> 45;
            case RIGHT -> 90;
            case DOWN_RIGHT -> 135;
            case DOWN -> 180;
            case DOWN_LEFT -> 225;
            case LEFT -> 270;
            case UP_LEFT -> 315;
        };
        g2.translate(getWidth() / 2.0, getHeight() / 2.0);
        g2.rotate(Math.toRadians(angle));
        Path2D.Double arrow = new Path2D.Double();
        arrow.moveTo(0, -12);
        arrow.lineTo(10, 0);
        arrow.lineTo(4, 0);
        arrow.lineTo(4, 11);
        arrow.lineTo(-4, 11);
        arrow.lineTo(-4, 0);
        arrow.lineTo(-10, 0);
        arrow.closePath();
        g2.setColor(isEnabled() ? Theme.HEADER : new Color(190, 190, 190));
        g2.fill(arrow);
        g2.dispose();
    }
}
