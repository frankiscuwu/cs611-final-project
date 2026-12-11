package GUI;

import BookingSystem.BookingListener;
import BookingSystem.BookingSystem;
import BookingSystem.FoodOrder;
import BookingSystem.Movie;
import BookingSystem.Showing;
import BookingSystem.Ticket;
import BookingSystem.customer.Customer;
import BookingSystem.customer.PreferredMembership;
import TheaterSystem.food.MenuItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Bookings Tab
public class MyBookingsPanel extends JPanel implements BookingListener {

    private final BookingSystem system;
    private String shownName = "";

    private final JTextField nameField = new JTextField(20);
    private final JButton upgradeButton = new JButton("Upgrade to Preferred...");
    private Customer shownCustomer; // the customer found by the last search, or null

    private final JLabel statusLabel = new JLabel("Enter the name you booked with.", SwingConstants.CENTER);
    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"Movie", "Theater", "City", "Date", "Time", "Seat", "Paid"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };

    private final JTable table = new JTable(model);
    private final JPanel foodList = new JPanel(); // the selected ticket's food, one line per item
    private List<Ticket> currentTickets = Collections.emptyList(); // lines up with the table rows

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
        top.add(statusLabel, BorderLayout.SOUTH); // hint

        this.add(top, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            showFood(); // update the side panel when a different booking is selected
        });
        this.add(new JScrollPane(table), BorderLayout.CENTER);
        this.add(buildFoodPanel(), BorderLayout.EAST);

        JButton foodButton = new JButton("Order Food...");
        foodButton.addActionListener(e -> openFoodOrder());
        JButton cancelButton = new JButton("Cancel Booking...");
        cancelButton.addActionListener(e -> cancelBooking());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttons.add(foodButton);
        buttons.add(cancelButton);
        this.add(buttons, BorderLayout.SOUTH);

        system.addListener(this); // keep the table up to date if a booking is made or cancelled elsewhere
    }

    private JPanel buildFoodPanel() {
        JLabel title = new JLabel("Food Ordered");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));

        foodList.setLayout(new BoxLayout(foodList, BoxLayout.Y_AXIS));
        foodList.setOpaque(false); // let the card's white background show through
        JScrollPane scroll = new JScrollPane(foodList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        Theme.card(panel);
        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.setPreferredSize(new Dimension(230, 0));
        return panel;
    }

    /** Lists the food ordered with the selected ticket in the side panel. */
    private void showFood() {
        foodList.removeAll();
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentTickets.size()) {
            foodList.add(new JLabel("Select a booking."));
        } else {
            List<FoodOrder> orders = system.getFoodOrders(currentTickets.get(row));
            if (orders.isEmpty()) foodList.add(new JLabel("No food ordered."));
            for (FoodOrder order : orders) {
                JLabel heading = new JLabel("Order #" + order.getId());
                heading.setFont(heading.getFont().deriveFont(Font.BOLD));
                foodList.add(heading);
                for (Map.Entry<MenuItem, Integer> item : order.getItems().entrySet()) {
                    foodList.add(new JLabel(item.getKey().getName() + " x" + item.getValue()));
                }
                foodList.add(new JLabel(String.format("Total: $%.2f", order.getTotal())));
                foodList.add(Box.createVerticalStrut(12));
            }
        }
        foodList.revalidate();
        foodList.repaint();
    }

    private void search() {
        shownName = nameField.getText().trim();
        refresh();
    }

    // set the customers member to preferred if they are basic
    private void upgrade() {
        Customer customer = shownCustomer;
        PreferredMembership preferred = new PreferredMembership();
        int choice = JOptionPane.showConfirmDialog(this,
                String.format("Upgrade %s to %s for $%.2f?\n\n%.0f%% off tickets and food%s.", customer.getName(),
                        preferred.getName(), BookingSystem.PREFERRED_UPGRADE_PRICE, preferred.getDiscount() * 100,
                        preferred.canBookLuxury() ? ", plus access to Luxury seats" : ""),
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

    // cancel the selected booking, with a confirmation dialog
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
        } catch (RuntimeException ex) { // ex: "Ticket already cancelled"
            JOptionPane.showMessageDialog(this, "Could not cancel: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        int oldRow = table.getSelectedRow();
        Ticket selected = oldRow < 0 ? null : currentTickets.get(oldRow);
        model.setRowCount(0);
        currentTickets = Collections.emptyList();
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
                    t.getSeatDescription(), String.format("$%.2f", t.getPricePaid())});
        }
        // keep the same booking selected, e.g. after ordering food for it
        int newRow = selected == null ? -1 : currentTickets.indexOf(selected);
        if (newRow >= 0) table.setRowSelectionInterval(newRow, newRow);
    }

    // BookingListener methods: refresh the table if a booking is made or cancelled elsewhere
    @Override public void ticketBooked(Ticket ticket) { refresh(); }
    @Override public void ticketCancelled(Ticket ticket) { refresh(); }
    @Override public void foodOrdered(FoodOrder order) { refresh(); }
    @Override public void membershipChanged(Customer customer) { refresh(); }
}
