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
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Tab listing the signed-in customer's bookings. */
public class MyBookingsPanel extends JPanel implements BookingListener {

    private final BookingSystem system;
    private final JButton upgradeButton = new JButton("Upgrade to Preferred...");
    private Customer shownCustomer; // the signed-in customer, or null when signed out

    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"Movie", "Theater", "City", "Date", "Time", "Tickets", "Paid"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };

    private final JTable table = new JTable(model);
    private final JPanel foodList = new JPanel(); // the selected ticket's food, one line per item
    private List<List<Ticket>> currentBookings = Collections.emptyList(); // one group of tickets per table row

    public MyBookingsPanel(BookingSystem system) {
        super(new BorderLayout(5, 5));
        this.system = system;

        upgradeButton.addActionListener(e -> upgrade());
        upgradeButton.setEnabled(false); // only for a signed-in Basic customer

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER));
        top.add(upgradeButton);

        this.add(top, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            showFood(); // update the side panel when a different booking is selected
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (e.getClickCount() == 2 && row >= 0 && row < currentBookings.size()) {
                    showSeats(currentBookings.get(row));
                }
            }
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

        JLabel hint = new JLabel("Tip: double-click a booking to see its seats.", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY); // quieter than the rest of the text

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(hint, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        this.add(bottom, BorderLayout.SOUTH);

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
        if (row < 0 || row >= currentBookings.size()) {
            foodList.add(new JLabel("Select a booking."));
        } else {
            List<FoodOrder> orders = new ArrayList<>();
            for (Ticket t : currentBookings.get(row)) orders.addAll(system.getFoodOrders(t));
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

    /** Shows this customer's bookings; null clears the tab when signing out. */
    public void setCustomer(Customer customer) {
        shownCustomer = customer;
        table.clearSelection(); // don't carry a selection over to another customer
        refresh();
    }

    /** Called when the window closes, so the system stops updating this panel. */
    public void stopListening() {
        system.removeListener(this);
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

    private List<Ticket> selectedBooking() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pick one of your bookings first.");
            return null;
        }
        return currentBookings.get(row);
    }

    /** Groups tickets by showing, keeping the order they come in. */
    static List<List<Ticket>> groupByShowing(List<Ticket> tickets) {
        Map<Showing, List<Ticket>> groups = new LinkedHashMap<>();
        for (Ticket t : tickets) {
            List<Ticket> list = groups.get(t.getShowing());
            if (list == null) {
                list = new ArrayList<>();
                groups.put(t.getShowing(), list);
            }
            list.add(t);
        }
        return new ArrayList<>(groups.values());
    }

    static String describeSeats(List<Ticket> booking) {
        if (booking.get(0).getSeat() == null) { // a showing is either all general admission or all assigned seats
            return "General admission" + (booking.size() > 1 ? " x" + booking.size() : "");
        }
        return booking.stream().map(Ticket::getSeatDescription).collect(Collectors.joining(", "));
    }

    // popup listing the seats in a booking, one per line
    private void showSeats(List<Ticket> booking) {
        StringBuilder text = new StringBuilder();
        for (Ticket t : booking) text.append(t.getSeatDescription()).append("\n");
        JOptionPane.showMessageDialog(this, text.toString().trim(), "Seats", JOptionPane.PLAIN_MESSAGE);
    }

    private void openFoodOrder() {
        List<Ticket> booking = selectedBooking();
        if (booking == null) return;
        new FoodOrderDialog(SwingUtilities.getWindowAncestor(this), system, booking).setVisible(true);
    }

    // cancel every ticket in the selected booking, with a confirmation dialog
    private void cancelBooking() {
        List<Ticket> booking = selectedBooking();
        if (booking == null) return;
        StringBuilder message = new StringBuilder("Cancel this booking?\n\n");
        for (Ticket t : booking) message.append(t).append("\n");
        boolean hasFood = false;
        for (Ticket t : booking) hasFood |= !system.getFoodOrders(t).isEmpty();
        if (hasFood) message.append("\nThe food ordered with it will be cancelled too.");
        int choice = JOptionPane.showConfirmDialog(this, message.toString(), "Cancel booking",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            for (Ticket t : booking) system.cancelTicket(t); // the table refreshes itself through ticketCancelled()
        } catch (RuntimeException ex) { // ex: "the showing has already started"
            JOptionPane.showMessageDialog(this, "Could not cancel: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        int oldRow = table.getSelectedRow();
        Showing selected = oldRow < 0 || oldRow >= currentBookings.size() ? null
                : currentBookings.get(oldRow).get(0).getShowing();
        model.setRowCount(0);
        currentBookings = Collections.emptyList();
        Customer customer = shownCustomer;
        upgradeButton.setEnabled(customer != null && !system.isPreferred(customer));
        
        List<Ticket> tickets = system.getCurrentTickets(customer);
        currentBookings = groupByShowing(tickets);
        
        int newRow = -1;
        for (List<Ticket> booking : currentBookings) {
            Showing s = booking.get(0).getShowing();
            double paid = 0;
            for (Ticket t : booking) paid += t.getPricePaid();
            model.addRow(new Object[]{
                    s.getMovies().stream().map(Movie::getTitle).collect(Collectors.joining(" + ")),
                    s.getTheater().getName(), s.getTheater().getCity(),
                    MainFrame.formatDate(s), MainFrame.formatTime(s),
                    booking.size(), String.format("$%.2f", paid)});
            if (s == selected) newRow = model.getRowCount() - 1;
        }
        // keep the same booking selected, e.g. after ordering food for it
        if (newRow >= 0) table.setRowSelectionInterval(newRow, newRow);
    }

    // BookingListener methods: refresh the table if a booking is made or cancelled elsewhere
    @Override public void ticketBooked(Ticket ticket) { refresh(); }
    @Override public void ticketCancelled(Ticket ticket) { refresh(); }
    @Override public void foodOrdered(FoodOrder order) { refresh(); }
    @Override public void membershipChanged(Customer customer) { refresh(); }
}
