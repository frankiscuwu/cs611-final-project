package GUI;

import BookingSystem.BookingSystem;
import BookingSystem.FoodOrder;
import BookingSystem.Ticket;
import BookingSystem.customer.Customer;
import TheaterSystem.food.FoodService;
import TheaterSystem.food.MenuItem;

import javax.swing.*;
import java.awt.*;
import java.text.ParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


// Orders food for a whole booking (every ticket the customer has for one showing).
// The order is saved against the booking's first ticket.
public class FoodOrderDialog extends JDialog {

    private static final int MAX_PER_ITEM = 10;

    private final BookingSystem system;
    private final Ticket ticket; // the booking's first ticket, which the order is saved under
    private final FoodService service;
    private final Map<MenuItem, JSpinner> quantities = new LinkedHashMap<>(); // maps each menu item to the spinner where the user chooses how many to order
    private final JLabel totalLabel = new JLabel("", SwingConstants.CENTER); // total price, located at the bottom, above the "Place Order" button

    public FoodOrderDialog(Window owner, BookingSystem system, List<Ticket> booking) {
        // Constructor: owner = the window that owns this popup, "Order Food" is the name of the popup (title), and ModalityType.APPLICATION_MODAL means the user must close this popup before interacting with the main window again.
        super(owner, "Order Food", ModalityType.APPLICATION_MODAL);
        this.system = system;
        this.ticket = booking.get(0);
        this.service = system.getFoodService(ticket.getShowing());

        // Build the top part of the popup: the theater name, seat description, and service description.
        JPanel top = new JPanel(new GridLayout(2, 1)); // two rows, one column
        top.add(new JLabel(ticket.getShowing().getTheater().getName() + "  |  " + MyBookingsPanel.describeSeats(booking),
                SwingConstants.CENTER));
        top.add(new JLabel(service.describeService(), SwingConstants.CENTER));

        // gridlayout, 0 rows means no set quantity. 3 columns: name, price, quantity. 10px horizontal gap, 5px vertical gap.
        JPanel menu = new JPanel(new GridLayout(0, 3, 10, 5)); // name | price | quantity
        menu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // padding

        // for each menu item, add a row to the grid and a spinner for the user to amount 
        for (MenuItem item : service.getMenu()) {
            JSpinner quantity = new JSpinner(new SpinnerNumberModel(0, 0, MAX_PER_ITEM, 1));
            quantity.addChangeListener(e -> updateTotal());
            quantities.put(item, quantity); // add to map
            menu.add(new JLabel(item.getName()));
            menu.add(new JLabel(String.format("$%.2f", item.getPrice()), SwingConstants.RIGHT));
            menu.add(quantity);
        }

        JScrollPane scroll = new JScrollPane(menu);
        scroll.setPreferredSize(new Dimension(420, 380)); // size of window
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton orderButton = new JButton("Place Order");
        Theme.primary(orderButton);
        orderButton.addActionListener(e -> placeOrder());

        JPanel orderRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        orderRow.add(orderButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(totalLabel, BorderLayout.NORTH);
        bottom.add(orderRow, BorderLayout.CENTER);

        // layout the popup: top = theater name, seat, service. center = menu items. bottom = total and place order button.
        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        updateTotal();
        pack(); // size the window to fit its contents
        setLocationRelativeTo(owner); // center the popup over the main window
    }

    // get items with quanity above 0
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
        Map<MenuItem, Integer> items = selected();
        for(Map.Entry<MenuItem, Integer> entry : items.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        Customer customer = ticket.getCustomer();
        double fee = items.isEmpty() ? 0 : service.getServiceFee(); // delivery fee, charged once per order
        String feeNote = fee > 0 ? String.format(" incl. $%.2f delivery fee", fee) : "";
        totalLabel.setText(String.format("Total: $%.2f", system.quoteFood(customer, total) + fee)
                + feeNote + SeatSelectionDialog.discountNote(customer));
    }

    private void placeOrder() {
        try {
            for (JSpinner spinner : quantities.values()) spinner.commitEdit(); // pick up typed numbers
            FoodOrder order = system.orderFood(ticket, selected()); // throws if nothing was chosen
            JOptionPane.showMessageDialog(this, order + SeatSelectionDialog.discountNote(ticket.getCustomer()),
                    "Order placed", JOptionPane.INFORMATION_MESSAGE);
            dispose(); // close the popup
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "Quantities must be whole numbers from 0 to " + MAX_PER_ITEM + ".",
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not order: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
