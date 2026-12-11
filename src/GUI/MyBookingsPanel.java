package GUI;

import BookingSystem.BookingListener;
import BookingSystem.BookingSystem;
import BookingSystem.FoodOrder;
import BookingSystem.Movie;
import BookingSystem.Showing;
import BookingSystem.Ticket;
import BookingSystem.customer.Customer;
import BookingSystem.customer.PreferredMembership;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.Collectors;

/**
 * "My Bookings" tab: the user enters their name and sees their current tickets,
 * can order food for or cancel any of them, and can upgrade their membership.
 * Observes BookingSystem, so the table updates itself after a booking, cancellation or food order.
 */
public class MyBookingsPanel extends JPanel implements BookingListener {

    private final BookingSystem system;
    private String shownName = ""; // whose bookings are on screen; blank until the first search

    private final JTextField nameField = new JTextField(20);
    private final JButton upgradeButton = new JButton("Upgrade to Preferred...");
    private Customer shownCustomer; // the customer found by the last search, or null

    private final JLabel statusLabel = new JLabel("Enter the name you booked with.", SwingConstants.CENTER);
    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"Movie", "Theater", "City", "Date", "Time", "Seat", "Paid", "Food Ordered"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JTable table = new JTable(model) {
        // hovering shows the full cell text, since food orders can be too long for the column
        @Override public String getToolTipText(MouseEvent e) {
            int row = rowAtPoint(e.getPoint()), col = columnAtPoint(e.getPoint());
            if (row < 0 || col < 0) return null;
            String text = String.valueOf(getValueAt(row, col));
            return text.isEmpty() ? null : text;
        }
    };
    private List<Ticket> currentTickets = List.of(); // lines up with the table rows

    public MyBookingsPanel(BookingSystem system) {
        super(new BorderLayout(5, 5));
        this.system = system;

        JButton viewButton = new JButton("View bookings");
        Theme.primary(viewButton);
        viewButton.addActionListener(e -> search());
        nameField.addActionListener(e -> search()); // pressing Enter works too

        upgradeButton.addActionListener(e -> upgrade());
        upgradeButton.setEnabled(false); // until a Basic customer is looked up

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchBar.add(new JLabel("Your name:"));
        searchBar.add(nameField);
        searchBar.add(viewButton);
        searchBar.add(upgradeButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(searchBar, BorderLayout.NORTH);
        top.add(statusLabel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton foodButton = new JButton("Order Food...");
        foodButton.addActionListener(e -> openFoodOrder());
        JButton cancelButton = new JButton("Cancel Booking...");
        cancelButton.addActionListener(e -> cancelBooking());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(foodButton);
        buttons.add(cancelButton);
        add(buttons, BorderLayout.SOUTH);

        system.addListener(this);
    }

    private void search() {
        shownName = nameField.getText().trim();
        refresh();
    }

    /** Confirms the price, then lets BookingSystem swap the membership (Customer.setMembership) and save it. */
    private void upgrade() {
        Customer customer = shownCustomer;
        PreferredMembership preferred = new PreferredMembership();
        int choice = JOptionPane.showConfirmDialog(this,
                String.format("Upgrade %s to %s for $%.2f?\n\n%.0f%% off tickets%s.", customer.getName(),
                        preferred.getName(), BookingSystem.PREFERRED_UPGRADE_PRICE, preferred.getDiscount() * 100,
                        preferred.canBookLuxury() ? " and access to Luxury seats" : ""),
                "Upgrade membership", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            double charged = system.upgradeToPreferred(customer);
            JOptionPane.showMessageDialog(this, String.format("%s is now a %s member!\nCharged: $%.2f",
                    customer.getName(), customer.getMembership().getName(), charged));
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not upgrade: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** The ticket selected in the table; if there is none, asks the user to pick one and returns null. */
    private Ticket selectedTicket() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pick one of your bookings first.");
            return null;
        }
        return currentTickets.get(row);
    }

    private void openFoodOrder() {
        Ticket ticket = selectedTicket();
        if (ticket == null) return;
        new FoodOrderDialog(SwingUtilities.getWindowAncestor(this), system, ticket).setVisible(true);
    }

    /** Confirms, then removes the ticket (and any food ordered with it) from the saved files. */
    private void cancelBooking() {
        Ticket ticket = selectedTicket();
        if (ticket == null) return;
        String message = "Cancel this booking?\n\n" + ticket;
        if (!system.getFoodOrders(ticket).isEmpty()) {
            message += "\n\nThe food ordered with it will be cancelled too.";
        }
        int choice = JOptionPane.showConfirmDialog(this, message, "Cancel booking",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            system.cancelTicket(ticket); // the table refreshes itself through ticketCancelled()
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Could not cancel: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        model.setRowCount(0);
        currentTickets = List.of();
        shownCustomer = system.findCustomer(shownName);
        upgradeButton.setEnabled(shownCustomer != null && !system.isPreferred(shownCustomer));
        if (shownName.isEmpty()) {
            statusLabel.setText("Enter the name you booked with.");
            return;
        }
        Customer customer = shownCustomer;
        if (customer == null) {
            statusLabel.setText("No customer named \"" + shownName + "\".");
            return;
        }
        currentTickets = system.getCurrentTickets(customer);
        statusLabel.setText(currentTickets.isEmpty()
                ? customer + " has no upcoming showings."
                : customer + ": " + currentTickets.size() + (currentTickets.size() == 1 ? " ticket" : " tickets"));
        for (Ticket t : currentTickets) {
            Showing s = t.getShowing();
            model.addRow(new Object[]{
                    s.getMovies().stream().map(Movie::getTitle).collect(Collectors.joining(" + ")),
                    s.getTheater().getName(), s.getTheater().getCity(),
                    MainFrame.formatDate(s), MainFrame.formatTime(s),
                    t.getSeatDescription(), String.format("$%.2f", t.getPricePaid()),
                    system.getFoodOrders(t).stream().map(FoodOrder::toString).collect(Collectors.joining("; "))});
        }
    }

    // ---- BookingListener: keep the table up to date ----
    @Override public void ticketBooked(Ticket ticket) { refresh(); }
    @Override public void ticketCancelled(Ticket ticket) { refresh(); }
    @Override public void foodOrdered(FoodOrder order) { refresh(); }
    @Override public void membershipChanged(Customer customer) { refresh(); }
}
