import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * The house screen: shows what the house ordered, how much of it the player carries and lets the
 * player deliver the order when everything is there.
 */
public class HousePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient GameController controller;
    private final transient House house;
    private final JLabel status = new JLabel(" ");

    /**
     * Builds the house screen.
     *
     * @param controller the controller that handles the delivery
     * @param model      the game model
     * @param house      the house the player is visiting
     */
    public HousePanel(GameController controller, GameModel model, House house) {
        this.controller = controller;
        this.house = house;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setPreferredSize(new Dimension(640, 520));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(173, 20, 87));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel title = new JLabel(house.getName().toUpperCase());
        title.setFont(Theme.font(Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel(model.getWorld().describeLocation(house.getX(), house.getY()));
        sub.setFont(Theme.font(Font.PLAIN, 14));
        sub.setForeground(new Color(252, 228, 236));
        JPanel texts = new JPanel(new java.awt.GridLayout(2, 1));
        texts.setOpaque(false);
        texts.add(title);
        texts.add(sub);
        header.add(texts, BorderLayout.WEST);
        ChipLabel xp = new ChipLabel();
        xp.setText("Reward: " + house.getOrder().getXpReward() + " XP");
        JPanel chipHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        chipHolder.setOpaque(false);
        chipHolder.add(xp);
        header.add(chipHolder, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel rows = new JPanel(new GridBagLayout());
        rows.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.gridy = 0;
        // One row per ordered item, showing how many matching candies the player carries
        Inventory inv = model.getPlayer().getInventory();
        for (OrderItem item : house.getOrder().getItems()) {
            JLabel what = new JLabel(item.describe(), item.isAnyFlavor() ? CandyIcon.ofType(item.getType(), 30)
                    : CandyIcon.of(item.toCandy(), 30), SwingConstants.LEFT);
            what.setFont(Theme.font(Font.PLAIN, 14));
            what.setIconTextGap(12);
            int have = inv.countMatching(item);
            JLabel haveLabel = new JLabel("You carry " + have, SwingConstants.RIGHT);
            haveLabel.setFont(Theme.font(Font.BOLD, 13));
            haveLabel.setForeground(have >= item.getQuantity() ? Theme.GOOD : Theme.BAD);
            gc.gridx = 0;
            gc.weightx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            rows.add(what, gc);
            gc.gridx = 1;
            gc.weightx = 0;
            rows.add(haveLabel, gc);
            gc.gridy++;
        }
        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.setOpaque(false);
        middle.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        middle.add(Theme.card("The residents ordered", rows), BorderLayout.CENTER);
        status.setFont(Theme.font(Font.BOLD, 13));
        status.setVerticalAlignment(SwingConstants.TOP);
        status.setPreferredSize(new Dimension(0, 70));
        middle.add(status, BorderLayout.SOUTH);
        add(middle, BorderLayout.CENTER);

        JButton deliver = Theme.button("Deliver Order", Theme.ACCENT, Color.WHITE);
        JButton close = Theme.button(house.isDelivered() ? "Close" : "Not Now", new Color(236, 239, 241), Theme.NEUTRAL);
        deliver.setPreferredSize(new Dimension(180, 42));
        close.setPreferredSize(new Dimension(140, 42));
        deliver.addActionListener(e -> deliver());
        close.addActionListener(e -> Theme.closeWindow(this));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttons.setOpaque(false);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        buttons.add(deliver);
        buttons.add(close);
        add(buttons, BorderLayout.SOUTH);

        if (house.isDelivered()) {
            deliver.setEnabled(false);
            showStatus("This order has already been delivered.", Theme.GOOD);
        } else {
            // Decide what the player can do: deliver, or see what is still missing
            java.util.List<String> missing = house.getShortages(model.getPlayer());
            if (missing.isEmpty()) {
                showStatus("You have enough candy. Deliver the order now?", Theme.GOOD);
            } else {
                deliver.setEnabled(false);
                StringBuilder sb = new StringBuilder("<html>You do not have enough candy to make this delivery yet. Missing:");
                for (String line : missing) {
                    sb.append("<br>&nbsp;&nbsp;- ").append(line);
                }
                showStatus(sb.append("</html>").toString(), Theme.BAD);
            }
        }
    }

    /**
     * Shows a message under the order.
     *
     * @param text  the message
     * @param color the text color
     */
    private void showStatus(String text, Color color) {
        status.setText(text);
        status.setForeground(color);
    }

    /**
     * Asks the controller to deliver the order. On success this screen closes and the controller
     * announces any promotion.
     */
    private void deliver() {
        DeliveryResult result = controller.attemptDelivery(house);
        if (result.getStatus() == DeliveryResult.Status.DELIVERED) {
            Component self = this;
            Theme.closeWindow(self);
            controller.afterDelivery(result);
        } else {
            showStatus("The order could not be delivered.", Theme.BAD);
        }
    }
}
