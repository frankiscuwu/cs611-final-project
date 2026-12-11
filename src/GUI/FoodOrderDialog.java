package GUI;

import BookingSystem.BookingSystem;
import BookingSystem.FoodOrder;
import BookingSystem.Ticket;
import TheaterSystem.food.FoodService;
import TheaterSystem.food.MenuItem;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.util.LinkedHashMap;
import java.util.Map;


public class FoodOrderDialog extends JDialog {

    private static final int MAX_PER_ITEM = 10;

    private final BookingSystem system;
    private final Ticket ticket;
    private final FoodService service;
    private final Map<MenuItem, JSpinner> quantities = new LinkedHashMap<>(); // maps each menu item to the spinner where the user chooses how many to order
    private final JLabel totalLabel = new JLabel("", SwingConstants.CENTER); // total price, located at the bottom, above the "Place Order" button

    public FoodOrderDialog(Window owner, BookingSystem system, Ticket ticket) {
        // Constructor: owner = the window that owns this popup, "Order Food" is the name of the popup (title), and ModalityType.APPLICATION_MODAL means the user must close this popup before interacting with the main window again.
        super(owner, "Order Food", ModalityType.APPLICATION_MODAL);
        this.system = system;
        this.ticket = ticket;
        this.service = system.getFoodService(ticket.getShowing());

        JPanel top = new JPanel(new GridLayout(2, 1)); // two rows, one column
        top.add(new JLabel(ticket.getShowing().getTheater().getName() + "  |  " + ticket.getSeatDescription(),
                SwingConstants.CENTER));
        top.add(new JLabel(service.describeService(), SwingConstants.CENTER));

        JPanel menu = new JPanel(new GridLayout(0, 3, 10, 5)); // name | price | quantity
        menu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        for (MenuItem item : service.getMenu()) {
            JSpinner quantity = new JSpinner(new SpinnerNumberModel(0, 0, MAX_PER_ITEM, 1));
            quantity.addChangeListener(e -> updateTotal());
            quantities.put(item, quantity);
            menu.add(new JLabel(item.getName()));
            menu.add(new JLabel(String.format("$%.2f", item.getPrice()), SwingConstants.RIGHT));
            menu.add(quantity);
        }
        JScrollPane scroll = new JScrollPane(menu);
        scroll.setPreferredSize(new Dimension(420, 380));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton orderButton = new JButton("Place Order");
        Theme.primary(orderButton);
        orderButton.addActionListener(e -> placeOrder());

        JPanel orderRow = new JPanel(new FlowLayout(FlowLayout.CENTER)); // keeps the button its natural width
        orderRow.add(orderButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(totalLabel, BorderLayout.NORTH);
        bottom.add(orderRow, BorderLayout.CENTER);

        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        updateTotal();
        pack();
        setLocationRelativeTo(owner);
    }

    /** The items with a quantity above zero. */
    private Map<MenuItem, Integer> selected() {
        Map<MenuItem, Integer> items = new LinkedHashMap<>();
        quantities.forEach((item, spinner) -> {
            int qty = (Integer) spinner.getValue();
            if (qty > 0) items.put(item, qty);
        });
        return items;
    }

    private void updateTotal() {
        double total = 0;
        for (Map.Entry<MenuItem, Integer> e : selected().entrySet()) {
            total += e.getKey().getPrice() * e.getValue();
        }
        double fee = service.getServiceFee();
        if (total == 0) {
            totalLabel.setText("Total: $0.00");
        } else if (fee > 0) {
            totalLabel.setText(String.format("Total: $%.2f (includes $%.2f fee)", total + fee, fee));
        } else {
            totalLabel.setText(String.format("Total: $%.2f", total));
        }
    }

    private void placeOrder() {
        try {
            for (JSpinner spinner : quantities.values()) spinner.commitEdit(); // pick up typed numbers
            FoodOrder order = system.orderFood(ticket, selected()); // throws if nothing was chosen
            JOptionPane.showMessageDialog(this, order.toString(), "Order placed", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Quantities must be whole numbers from 0 to " + MAX_PER_ITEM + ".",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not order: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
