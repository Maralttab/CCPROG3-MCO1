import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * A small picture of a candy drawn with Java 2D (so no image files are needed). The shape comes from
 * the candy type and the color from the flavor.
 */
public class CandyIcon implements Icon {
    private final CandyType type;
    private final Color color;
    private final int size;

    /**
     * Creates a candy icon.
     *
     * @param type  the kind of candy to draw
     * @param color the main color (candy corn and candy cane use their own colors)
     * @param size  the width and height of the icon in pixels
     */
    public CandyIcon(CandyType type, Color color, int size) {
        this.type = type;
        this.color = color;
        this.size = size;
    }

    /**
     * Creates the icon of a specific candy.
     *
     * @param candy the candy (type and flavor)
     * @param size  the icon size in pixels
     * @return the icon
     */
    public static CandyIcon of(Candy candy, int size) {
        return new CandyIcon(candy.getType(), colorOf(candy.getFlavor()), size);
    }

    /**
     * Creates a neutral icon for a candy type in any flavor.
     *
     * @param type the candy type
     * @param size the icon size in pixels
     * @return the icon
     */
    public static CandyIcon ofType(CandyType type, int size) {
        return new CandyIcon(type, new Color(186, 160, 205), size);
    }

    /**
     * Gets the color that stands for a flavor.
     *
     * @param flavor the flavor, or null for candy without flavor
     * @return the color
     */
    public static Color colorOf(Flavor flavor) {
        if (flavor == null) {
            return Color.WHITE;
        }
        // Each flavor has its own color
        return switch (flavor) {
            case UBE -> new Color(142, 68, 173);
            case MANGO -> new Color(255, 179, 0);
            case MACAPUNO -> new Color(207, 216, 220);
            case PANDAN -> new Color(67, 160, 71);
            case CANDY_CORN -> new Color(255, 167, 38);
            case TABLEA -> new Color(121, 85, 72);
            case MELON -> new Color(156, 204, 101);
            case JACKFRUIT -> new Color(251, 192, 45);
            case DURIAN -> new Color(192, 202, 51);
            case GUYABANO -> new Color(128, 203, 196);
        };
    }

    /**
     * Mixes two colors.
     *
     * @param a the first color
     * @param b the second color
     * @param t how much of b to use (0 to 1)
     * @return the mixed color
     */
    private static Color mix(Color a, Color b, double t) {
        return new Color((int) (a.getRed() * (1 - t) + b.getRed() * t),
                (int) (a.getGreen() * (1 - t) + b.getGreen() * t),
                (int) (a.getBlue() * (1 - t) + b.getBlue() * t));
    }

    /**
     * Draws the candy.
     *
     * @param c the component the icon is painted on
     * @param g the graphics context
     * @param x the left edge of the icon
     * @param y the top edge of the icon
     */
    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        switch (type) {
            case LOLLIPOP -> drawLollipop(g2);
            case CANDY_CORN -> drawCandyCorn(g2);
            case GUMMY -> drawGummy(g2);
            case MARSHMALLOW -> drawMarshmallow(g2);
            case PASTILLAS -> drawPastillas(g2);
            case YEMA -> drawYema(g2);
            case POLVORON -> drawPolvoron(g2);
            case CANDY_CANE -> drawCandyCane(g2);
        }
        g2.dispose();
    }

    /**
     * Draws a lollipop: a stick and a round head with a light swirl.
     *
     * @param g2 the graphics context, moved to the icon's top-left corner
     */
    private void drawLollipop(Graphics2D g2) {
        g2.setColor(new Color(215, 204, 200));
        g2.setStroke(new BasicStroke(size * 0.07f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(size * 0.5, size * 0.66, size * 0.5, size * 0.94));
        // The head is a circle; the swirl is drawn with two light arcs
        double head = size * 0.66;
        double left = (size - head) / 2;
        double top = size * 0.04;
        g2.setColor(color);
        g2.fill(new Ellipse2D.Double(left, top, head, head));
        g2.setColor(new Color(255, 255, 255, 150));
        g2.setStroke(new BasicStroke(size * 0.05f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double cx = size * 0.5;
        double cy = top + head / 2;
        g2.draw(new Arc2D.Double(cx - head * 0.34, cy - head * 0.34, head * 0.68, head * 0.68, 30, 250, Arc2D.OPEN));
        g2.draw(new Arc2D.Double(cx - head * 0.17, cy - head * 0.17, head * 0.34, head * 0.34, 210, 250, Arc2D.OPEN));
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(new Ellipse2D.Double(left, top, head, head));
    }

    /**
     * Draws a candy corn: a rounded triangle with white, orange and yellow bands.
     *
     * @param g2 the graphics context, moved to the icon's top-left corner
     */
    private void drawCandyCorn(Graphics2D g2) {
        // A rounded triangle filled in three bands: white tip, orange middle, yellow base
        Path2D.Double shape = new Path2D.Double();
        shape.moveTo(size * 0.50, size * 0.08);
        shape.lineTo(size * 0.86, size * 0.80);
        shape.quadTo(size * 0.89, size * 0.92, size * 0.77, size * 0.92);
        shape.lineTo(size * 0.23, size * 0.92);
        shape.quadTo(size * 0.11, size * 0.92, size * 0.14, size * 0.80);
        shape.closePath();
        Graphics2D clipped = (Graphics2D) g2.create();
        clipped.clip(shape);
        clipped.setColor(new Color(255, 248, 225));
        clipped.fillRect(0, 0, size, (int) (size * 0.38));
        clipped.setColor(new Color(255, 167, 38));
        clipped.fillRect(0, (int) (size * 0.38), size, (int) (size * 0.27));
        clipped.setColor(new Color(255, 213, 79));
        clipped.fillRect(0, (int) (size * 0.65), size, size);
        clipped.dispose();
        g2.setColor(new Color(191, 120, 20));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(shape);
    }

    /**
     * Draws a gummy bear.
     *
     * @param g2 the graphics context, moved to the icon's top-left corner
     */
    private void drawGummy(Graphics2D g2) {
        double s = size;
        // A gummy bear is a head, two ears, two arms, two legs and a body, all drawn as ovals
        Color fill = new Color(color.getRed(), color.getGreen(), color.getBlue(), 230);
        Ellipse2D[] parts = {
            new Ellipse2D.Double(.22 * s, .08 * s, .2 * s, .2 * s), new Ellipse2D.Double(.58 * s, .08 * s, .2 * s, .2 * s),
            new Ellipse2D.Double(.10 * s, .50 * s, .22 * s, .2 * s), new Ellipse2D.Double(.68 * s, .50 * s, .22 * s, .2 * s),
            new Ellipse2D.Double(.26 * s, .62 * s, .2 * s, .3 * s), new Ellipse2D.Double(.54 * s, .62 * s, .2 * s, .3 * s),
            new Ellipse2D.Double(.24 * s, .44 * s, .52 * s, .40 * s), new Ellipse2D.Double(.26 * s, .14 * s, .48 * s, .42 * s)};
        g2.setStroke(new BasicStroke(1.2f));
        for (Ellipse2D p : parts) {
            g2.setColor(fill);
            g2.fill(p);
        }
        g2.setColor(color.darker());
        for (Ellipse2D p : parts) {
            g2.draw(p);
        }
        g2.setColor(fill);
        g2.fill(parts[6]);
        g2.fill(parts[7]);
        g2.setColor(new Color(60, 40, 40));
        g2.fill(new Ellipse2D.Double(.38 * s, .30 * s, .06 * s, .07 * s));
        g2.fill(new Ellipse2D.Double(.56 * s, .30 * s, .06 * s, .07 * s));
        g2.setColor(new Color(255, 255, 255, 140));
        g2.setStroke(new BasicStroke(size * 0.04f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Arc2D.Double(.31 * s, .19 * s, .2 * s, .2 * s, 100, 80, Arc2D.OPEN));
    }

    /**
     * Draws a marshmallow: a soft pastel cylinder.
     *
     * @param g2 the graphics context, moved to the icon's top-left corner
     */
    private void drawMarshmallow(Graphics2D g2) {
        double s = size;
        // A pastel cylinder: a rounded body with a lighter top
        g2.setColor(mix(color, Color.WHITE, 0.45));
        g2.fill(new RoundRectangle2D.Double(.2 * s, .26 * s, .6 * s, .56 * s, .22 * s, .22 * s));
        g2.setColor(mix(color, Color.WHITE, 0.72));
        g2.fill(new Ellipse2D.Double(.2 * s, .18 * s, .6 * s, .22 * s));
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(new RoundRectangle2D.Double(.2 * s, .26 * s, .6 * s, .56 * s, .22 * s, .22 * s));
        g2.draw(new Ellipse2D.Double(.2 * s, .18 * s, .6 * s, .22 * s));
    }

    /**
     * Draws a pastillas: a cream log with a colored band and twisted ends.
     *
     * @param g2 the graphics context, moved to the icon's top-left corner
     */
    private void drawPastillas(Graphics2D g2) {
        double s = size;
        twist(g2, .2 * s, 0.03 * s, color, -1);
        twist(g2, .8 * s, 0.97 * s, color, 1);
        // A cream log with a colored band and twisted ends
        RoundRectangle2D.Double log = new RoundRectangle2D.Double(.18 * s, .34 * s, .64 * s, .32 * s, .14 * s, .14 * s);
        g2.setColor(new Color(255, 248, 225));
        g2.fill(log);
        Graphics2D clipped = (Graphics2D) g2.create();
        clipped.clip(log);
        clipped.setColor(color);
        clipped.fillRect((int) (.42 * s), 0, (int) (.16 * s), size);
        clipped.dispose();
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(log);
    }

    /**
     * Draws a yema: a colored ball with twisted paper ends.
     *
     * @param g2 the graphics context, moved to the icon's top-left corner
     */
    private void drawYema(Graphics2D g2) {
        double s = size;
        Color paper = new Color(250, 250, 250);
        twist(g2, .24 * s, 0.04 * s, paper, -1);
        twist(g2, .76 * s, 0.96 * s, paper, 1);
        g2.setColor(color);
        // A colored ball with twisted paper on both sides
        g2.fill(new Ellipse2D.Double(.22 * s, .22 * s, .56 * s, .56 * s));
        g2.setColor(new Color(255, 255, 255, 120));
        g2.fill(new Ellipse2D.Double(.32 * s, .30 * s, .16 * s, .12 * s));
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(new Ellipse2D.Double(.22 * s, .22 * s, .56 * s, .56 * s));
    }

    /**
     * Draws a polvoron: a wrapped rectangle with a colored center.
     *
     * @param g2 the graphics context, moved to the icon's top-left corner
     */
    private void drawPolvoron(Graphics2D g2) {
        double s = size;
        Color light = mix(color, Color.WHITE, 0.5);
        twist(g2, .18 * s, 0.03 * s, light, -1);
        twist(g2, .82 * s, 0.97 * s, light, 1);
        // A white wrapper with a colored center
        g2.setColor(new Color(250, 250, 250));
        g2.fill(new RoundRectangle2D.Double(.16 * s, .30 * s, .68 * s, .40 * s, .12 * s, .12 * s));
        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Double(.24 * s, .36 * s, .52 * s, .28 * s, .08 * s, .08 * s));
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(new RoundRectangle2D.Double(.16 * s, .30 * s, .68 * s, .40 * s, .12 * s, .12 * s));
    }

    /**
     * Draws a twisted wrapper end (a small triangle) on one side of a candy.
     *
     * @param g2    the graphics context
     * @param baseX the x of the point where the twist joins the candy
     * @param tipX  the x of the outer edge of the twist
     * @param fill  the color of the twist
     * @param side  -1 for the left end, 1 for the right end
     */
    private void twist(Graphics2D g2, double baseX, double tipX, Color fill, int side) {
        double mid = size * 0.5;
        Path2D.Double t = new Path2D.Double();
        t.moveTo(baseX, mid);
        t.lineTo(tipX, mid - size * 0.14);
        t.lineTo(tipX, mid + size * 0.14);
        t.closePath();
        g2.setColor(fill);
        g2.fill(t);
        g2.setColor(fill.darker());
        g2.setStroke(new BasicStroke(1.1f));
        g2.draw(t);
    }

    /**
     * Draws a candy cane with red and white stripes.
     *
     * @param g2 the graphics context, moved to the icon's top-left corner
     */
    private void drawCandyCane(Graphics2D g2) {
        double s = size;
        // The cane is one curved path drawn three times: dark outline, white body, red dashes
        Path2D.Double cane = new Path2D.Double();
        cane.moveTo(.36 * s, .93 * s);
        cane.lineTo(.36 * s, .38 * s);
        cane.curveTo(.36 * s, .04 * s, .80 * s, .04 * s, .80 * s, .36 * s);
        float w = (float) (s * 0.17);
        g2.setColor(new Color(176, 0, 32));
        g2.setStroke(new BasicStroke(w + 2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(cane);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(cane);
        g2.setColor(new Color(229, 57, 53));
        float dash = (float) (s * 0.09);
        g2.setStroke(new BasicStroke(w, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f,
                new float[] {dash, dash}, 0f));
        g2.draw(cane);
    }

    /** @return the width of the icon in pixels */
    @Override
    public int getIconWidth() {
        return size;
    }

    /** @return the height of the icon in pixels */
    @Override
    public int getIconHeight() {
        return size;
    }
}
