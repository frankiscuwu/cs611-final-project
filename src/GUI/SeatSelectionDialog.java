package GUI;

import BookingSystem.BookingSystem;
import BookingSystem.Showing;
import BookingSystem.Ticket;
import BookingSystem.customer.Customer;
import TheaterSystem.seating.LuxurySeat;
import TheaterSystem.seating.Parking;
import TheaterSystem.seating.Reservable;
import TheaterSystem.seating.Seat;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

// gold = luxury
// blue = enhanced
// green = basic (and parking)
// scarlet = selected, dark gray = taken, light gray = needs Preferred membership
// a legend under the seats explains the colors
public class SeatSelectionDialog extends JDialog {

    private static final Color LUXURY = new Color(240, 200, 90); // gold
    private static final Color ENHANCED = new Color(150, 190, 240); // blue
    private static final Color BASIC = new Color(0, 200, 0); // green
    private static final Color UNAVAILABLE = new Color(0xD0D0D0); // light gray, unlike dark gray taken seats
    private static final String UNAVAILABLE_STYLE = "disabledBackground: #D0D0D0; disabledText: #808080";
    private static final int PARKING_PER_ROW = 5;

    private final BookingSystem system;
    private final Showing showing;
    private final Customer customer; // the signed-in customer booking these seats
    private final Map<JToggleButton, Reservable> buttons = new LinkedHashMap<>(); // maps seat selection to something that can be reserved.
    private final JLabel totalLabel = new JLabel("Total: $0.00", SwingConstants.CENTER);

    public SeatSelectionDialog(JFrame owner, BookingSystem system, Showing showing, Customer customer) {
        super(owner, "Book — " + showing.getMovie().getTitle(), true);
        this.system = system;
        this.showing = showing;
        this.customer = customer;

        // e.g. "AMC BOSTON  |  Fri, Dec 18, 2026  |  8:45 PM - 11:15 PM"
        JLabel header = new JLabel(showing.getTheater().getName() + "  |  "
                + MainFrame.formatDate(showing) + "  |  " + MainFrame.formatTime(showing), SwingConstants.CENTER);
        JLabel screen = new JLabel("[ SCREEN ]", SwingConstants.CENTER);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(header);
        top.add(screen);

        JButton book = new JButton("Book Selected");
        Theme.primary(book);
        book.addActionListener(e -> bookSelected());

        JPanel bookRow = new JPanel(new FlowLayout(FlowLayout.CENTER)); // keeps the button its natural width
        bookRow.add(book);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buildLegend(), BorderLayout.NORTH);
        bottom.add(totalLabel, BorderLayout.CENTER);
        bottom.add(bookRow, BorderLayout.SOUTH);

        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(buildGrid(), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    /** The ID saved in Bookings.txt, e.g. "A3" for a seat or "P12" for a parking spot. */
    static String idOf(Reservable r) {
        if (r instanceof Seat) return ((Seat) r).getSeatId();
        if (r instanceof Parking) return "P" + ((Parking) r).getSpotNumber();
        return r.toString();
    }

   // for showing the discount in the total if any
    static String discountNote(Customer customer) {
        if (customer == null || customer.getMembership().getDiscount() == 0) return "";
        return String.format(" (%s %.0f%% discount applied)", customer.getMembership().getName(),
                customer.getMembership().getDiscount() * 100);
    }

    private static double priceOf(Reservable r) {
        if (r instanceof Seat) return ((Seat) r).getPrice();
        if (r instanceof Parking) return ((Parking) r).getPrice();
        return 0;
    }

    private static Color colorOf(Reservable r) {
        if (r instanceof Seat) {
            switch (((Seat) r).getCategory()) {
                case "Luxury": return LUXURY;
                case "Enhanced": return ENHANCED;
                default: return BASIC;
            }
        }
        return BASIC;
    }

    private static String rowOf(Reservable r) {
        if (r instanceof Seat) return ((Seat) r).getSeatId().substring(0, 1);
        if (r instanceof Parking) return String.format("%03d", (((Parking) r).getSpotNumber() - 1) / PARKING_PER_ROW);
        return "";
    }

    private JPanel buildGrid() {
        // Group into rows, keeping row order (A, B, C... or 000, 001...)
        Map<String, List<Reservable>> rows = new TreeMap<>();
        for (Reservable r : showing.getTheater().getReservables()) {
            rows.computeIfAbsent(rowOf(r), k -> new ArrayList<>()).add(r);
        }

        JPanel grid = new JPanel(new GridLayout(rows.size(), 1, 5, 5));
        grid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        for (List<Reservable> row : rows.values()) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            for (Reservable r : row) {
                rowPanel.add(makeButton(r));
            }
            grid.add(rowPanel);
        }
        return grid;
    }

    private JPanel buildLegend() {
        Map<String, Reservable> types = new LinkedHashMap<>();
        boolean anyRestricted = false;
        for (String category : new String[]{"Basic", "Enhanced", "Luxury", "Parking"}) { // cheapest first
            for (Reservable r : showing.getTheater().getReservables()) {
                if (!r.getCategory().equals(category)) continue;
                types.putIfAbsent(category, r);
                if (!isValidSeatForMembership(r, customer)) anyRestricted = true;
            }
        }

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 4));
        types.forEach((category, example) ->
                legend.add(legendItem(colorOf(example), String.format("%s $%.2f", category, example.getPrice()))));
        legend.add(legendItem(Theme.SCARLET, "Selected"));
        legend.add(legendItem(Theme.TAKEN, "Taken"));
        if (anyRestricted) legend.add(legendItem(UNAVAILABLE, "Preferred members only"));
        return legend;
    }

    // a small colored square followed by its label
    private static JLabel legendItem(Color color, String text) {
        JLabel label = new JLabel(text);
        label.setIcon(new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillRect(x, y, 14, 14);
                g.setColor(Color.GRAY);
                g.drawRect(x, y, 13, 13);
            }
            public int getIconWidth() { return 14; }
            public int getIconHeight() { return 14; }
        });
        label.setIconTextGap(6);
        return label;
    }

    private JToggleButton makeButton(Reservable r) {
        String id = idOf(r);
        Reservable seat = r;
        JToggleButton b = new JToggleButton(id);
        b.setToolTipText(r.toString());  // Seat/Parking toString shows category and price

        if (showing.isBooked(seat)) {
            b.setEnabled(false); // Theme colors disabled seats as taken
        } else if (!isValidSeatForMembership(r, customer)) {
            b.setEnabled(false);
            b.putClientProperty("FlatLaf.style", UNAVAILABLE_STYLE); // light gray, so it doesn't look taken
            b.setToolTipText(r + " (requires Preferred membership)");
        } else {
            b.setBackground(colorOf(r));
            b.addActionListener(e -> updateTotal()); // Theme colors selected seats
        }
        buttons.put(b, r);
        return b;
    }

    private List<Reservable> selected() {
        List<Reservable> chosen = new ArrayList<>();
        buttons.forEach((b, r) -> { if (b.isSelected()) chosen.add(r); });
        return chosen;
    }

    // full price of the selection; any member discount is shown on confirmation
    private void updateTotal() {
        double total = 0;
        for (Reservable r : selected()) total += priceOf(r);
        totalLabel.setText(String.format("Total: $%.2f", total));
    }

    private void bookSelected() {
        List<Reservable> chosen = selected();
        if (chosen.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select at least one.");
            return;
        }

        List<Ticket> tickets = new ArrayList<>();
        try {
            List<String> ids = new ArrayList<>();
            double paid = 0;
            for (Reservable r : chosen) {
                Ticket ticket = system.book(customer, showing, r);
                tickets.add(ticket);
                ids.add(idOf(r));
                paid += ticket.getPricePaid();
            }
            JOptionPane.showMessageDialog(this, "Booked " + String.join(", ", ids) + " for " + customer.getName()
                    + String.format("!\nTotal: $%.2f", paid) + discountNote(customer));
            dispose();
        } catch (RuntimeException ex) {
            // All or nothing: undo any seats booked before the one that failed
            for (Ticket ticket : tickets) system.cancelTicket(ticket);
            JOptionPane.showMessageDialog(this, "Could not book: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // returns true if the customer's membership allows this seat.
    private static boolean isValidSeatForMembership(Reservable r, Customer customer) {
        return !(r instanceof LuxurySeat) || customer.getMembership().canBookLuxury();
    }
}
