import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.ToolTipManager;

/**
 * Draws the accessible part of the world: the tiles, the buildings and the player. It uses the
 * {@link BuildingVisitor} so that every kind of building draws itself the right way.
 */
public class WorldView extends JPanel implements BuildingVisitor {
    private static final long serialVersionUID = 1L;
    private static final int MARGIN = 30;

    private final transient GameModel model;
    private int left;
    private int top;
    private int cell;

    // state used while one building is being drawn
    private transient Graphics2D pen;
    private double bx;
    private double by;
    private double bs;

    /**
     * Creates the map view.
     *
     * @param model the game model to draw
     */
    public WorldView(GameModel model) {
        this.model = model;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(640, 640));
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    /**
     * Works out the size and position of the grid for the current window size and world size.
     */
    private void computeGeometry() {
        int n = model.getWorld().getRadius() * 2 + 1;
        cell = Math.max(10, Math.min((getWidth() - MARGIN - 10) / n, (getHeight() - MARGIN - 10) / n));
        int grid = cell * n;
        left = MARGIN + (getWidth() - MARGIN - grid) / 2;
        top = MARGIN + (getHeight() - MARGIN - grid) / 2;
    }

    /**
     * Draws the row and column numbers, the tiles, the buildings and the player.
     *
     * @param g the graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        computeGeometry();
        World world = model.getWorld();
        int radius = world.getRadius();
        int n = radius * 2 + 1;

        // Draw the column numbers above the grid and the row numbers beside it
        g2.setFont(Theme.font(Font.BOLD, Math.max(10, Math.min(14, cell / 3))));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Theme.HEADER);
        for (int i = 0; i < n; i++) {
            String label = String.valueOf(i);
            g2.drawString(label, left + i * cell + (cell - fm.stringWidth(label)) / 2, top - 8);
            g2.drawString(label, left - 8 - fm.stringWidth(label), top + i * cell + (cell + fm.getAscent()) / 2 - 3);
        }

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                // Each tile: draw the floor, then let the building (if any) draw itself through the visitor
                double x = left + c * cell + 2;
                double y = top + r * cell + 2;
                double size = cell - 4;
                g2.setColor((r + c) % 2 == 0 ? new Color(252, 238, 248) : new Color(247, 228, 243));
                g2.fill(new RoundRectangle2D.Double(x, y, size, size, 10, 10));
                Building b = world.getBuildingAt(c - radius, radius - r);
                if (b != null) {
                    pen = g2;
                    bx = x;
                    by = y;
                    bs = size;
                    b.accept(this);
                }
            }
        }
        // The player token is drawn last so that it is on top
        drawPlayer(g2, radius);
        g2.dispose();
    }

    /**
     * Draws the player as a yellow token with the first letter of the player's name.
     *
     * @param g2     the graphics context
     * @param radius the radius of the world
     */
    private void drawPlayer(Graphics2D g2, int radius) {
        Player p = model.getPlayer();
        double size = (cell - 4) * 0.62;
        double cx = left + (p.getX() + radius) * cell + cell / 2.0;
        double cy = top + (radius - p.getY()) * cell + cell / 2.0;
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fill(new Ellipse2D.Double(cx - size / 2 + 2, cy - size / 2 + 3, size, size));
        g2.setColor(new Color(255, 202, 40));
        g2.fill(new Ellipse2D.Double(cx - size / 2, cy - size / 2, size, size));
        g2.setColor(new Color(191, 144, 0));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Double(cx - size / 2, cy - size / 2, size, size));
        g2.setFont(Theme.font(Font.BOLD, (int) (size * 0.6)));
        FontMetrics fm = g2.getFontMetrics();
        String initial = p.getName().substring(0, 1).toUpperCase();
        g2.setColor(new Color(70, 50, 0));
        g2.drawString(initial, (float) (cx - fm.stringWidth(initial) / 2.0), (float) (cy + fm.getAscent() / 2.0 - 2));
    }

    /**
     * Draws a label centered in the building's box.
     *
     * @param text  the text
     * @param cx    the horizontal center
     * @param cy    the vertical center
     * @param color the text color
     */
    private void label(String text, double cx, double cy, Color color) {
        pen.setFont(Theme.font(Font.BOLD, Math.max(9, (int) (bs * 0.30))));
        FontMetrics fm = pen.getFontMetrics();
        pen.setColor(color);
        pen.drawString(text, (float) (cx - fm.stringWidth(text) / 2.0), (float) (cy + fm.getAscent() / 2.0 - 2));
    }

    /**
     * Draws a roof and a body for a house-like building.
     *
     * @param body the color of the walls
     * @param roof the color of the roof
     */
    private void drawHouseShape(Color body, Color roof) {
        pen.setColor(body);
        pen.fill(new RoundRectangle2D.Double(bx + bs * 0.18, by + bs * 0.44, bs * 0.64, bs * 0.44, 6, 6));
        Path2D.Double r = new Path2D.Double();
        r.moveTo(bx + bs * 0.08, by + bs * 0.48);
        r.lineTo(bx + bs * 0.5, by + bs * 0.12);
        r.lineTo(bx + bs * 0.92, by + bs * 0.48);
        r.closePath();
        pen.setColor(roof);
        pen.fill(r);
    }

    /**
     * Draws a factory: orange walls, a saw-tooth roof, a chimney and the factory number.
     *
     * @param factory the factory being drawn
     */
    @Override
    public void visit(Factory factory) {
        pen.setColor(new Color(121, 85, 72));
        pen.fill(new RoundRectangle2D.Double(bx + bs * 0.64, by + bs * 0.10, bs * 0.14, bs * 0.34, 3, 3));
        pen.setColor(new Color(255, 138, 101));
        pen.fill(new RoundRectangle2D.Double(bx + bs * 0.12, by + bs * 0.40, bs * 0.76, bs * 0.48, 6, 6));
        Path2D.Double saw = new Path2D.Double();
        saw.moveTo(bx + bs * 0.12, by + bs * 0.42);
        saw.lineTo(bx + bs * 0.12, by + bs * 0.22);
        saw.lineTo(bx + bs * 0.37, by + bs * 0.42);
        saw.lineTo(bx + bs * 0.37, by + bs * 0.22);
        saw.lineTo(bx + bs * 0.62, by + bs * 0.42);
        saw.closePath();
        pen.setColor(new Color(216, 67, 21));
        pen.fill(saw);
        label(factory.getName().replace("Factory ", ""), bx + bs * 0.5, by + bs * 0.66, Color.WHITE);
    }

    /**
     * Draws a house: pink while its order is pending, green with a check mark once delivered.
     *
     * @param house the house being drawn
     */
    @Override
    public void visit(House house) {
        if (house.isDelivered()) {
            drawHouseShape(new Color(165, 214, 167), new Color(46, 125, 50));
            pen.setColor(Color.WHITE);
            pen.setStroke(new BasicStroke(Math.max(2f, (float) (bs * 0.07)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            pen.draw(new Path2D.Double() {
                private static final long serialVersionUID = 1L;
                {
                    moveTo(bx + bs * 0.34, by + bs * 0.66);
                    lineTo(bx + bs * 0.46, by + bs * 0.78);
                    lineTo(bx + bs * 0.68, by + bs * 0.54);
                }
            });
        } else {
            drawHouseShape(new Color(244, 143, 177), new Color(173, 20, 87));
            label(house.getName().replace("House ", ""), bx + bs * 0.5, by + bs * 0.68, Color.WHITE);
        }
    }

    /**
     * Draws the player's home: a purple house with a yellow star.
     *
     * @param home the home being drawn
     */
    @Override
    public void visit(PlayerHome home) {
        drawHouseShape(new Color(149, 117, 205), new Color(81, 45, 168));
        double cx = bx + bs * 0.5;
        double cy = by + bs * 0.68;
        double outer = bs * 0.16;
        double inner = outer * 0.45;
        Path2D.Double star = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double radius = i % 2 == 0 ? outer : inner;
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            double px = cx + Math.cos(angle) * radius;
            double py = cy + Math.sin(angle) * radius;
            if (i == 0) {
                star.moveTo(px, py);
            } else {
                star.lineTo(px, py);
            }
        }
        star.closePath();
        pen.setColor(new Color(255, 213, 79));
        pen.fill(star);
    }

    /**
     * Describes the tile under the mouse.
     *
     * @param event the mouse event
     * @return the tooltip text, or null outside the grid
     */
    @Override
    public String getToolTipText(MouseEvent event) {
        World world = model.getWorld();
        int radius = world.getRadius();
        int n = radius * 2 + 1;
        int c = (event.getX() - left) / Math.max(1, cell);
        int r = (event.getY() - top) / Math.max(1, cell);
        if (event.getX() < left || event.getY() < top || c < 0 || c >= n || r < 0 || r >= n) {
            return null;
        }
        int x = c - radius;
        int y = radius - r;
        Building b = world.getBuildingAt(x, y);
        String where = world.describeLocation(x, y);
        String text = b == null ? "Empty tile - " + where : b.getName() + " - " + where;
        if (b instanceof House) {
            text += ((House) b).isDelivered() ? " (delivered)" : " (order pending)";
        }
        if (x == model.getPlayer().getX() && y == model.getPlayer().getY()) {
            text += "  [you are here]";
        }
        return text;
    }
}
