package GUI;

import BookingSystem.BookingSystem;
import BookingSystem.Showing;
import BookingSystem.Ticket;
import BookingSystem.customer.Customer;
import TheaterSystem.seating.Parking;
import TheaterSystem.seating.Reservable;
import TheaterSystem.seating.Seat;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * A popup showing everything reservable for one showing:
 * seats for an indoor theater, parking spots for a drive-in.
 * Gold = luxury, blue = enhanced, gray = basic / parking, green = selected, red = taken.
 */
public class SeatSelectionDialog extends JDialog {

    private static final Color LUXURY = new Color(240, 200, 90); // gold
    private static final Color ENHANCED = new Color(150, 190, 240); // blue
    private static final Color BASIC = new Color(220, 220, 220); // gray
    private static final Color SELECTED = new Color(100, 180, 100); // green
    private static final Color TAKEN = new Color(200, 80, 80); // red
    private static final int PARKING_PER_ROW = 5;

    private final BookingSystem system;
    private final Showing showing;
    private final Map<JToggleButton, Reservable> buttons = new LinkedHashMap<>(); // maps seat selection to something that can be reserved.
    private final JLabel totalLabel = new JLabel("Total: $0.00", SwingConstants.CENTER); // cost

    public SeatSelectionDialog(JFrame owner, BookingSystem system, Showing showing) {
        super(owner, "Book — " + showing.getMovie().getTitle(), true);   // modal
        this.system = system;
        this.showing = showing;

        JLabel header = new JLabel(showing.getTheater().getName() + "  |  "
                + showing.getStartTime() + " " + showing.getEndTime(), SwingConstants.CENTER);
        JLabel screen = new JLabel("[ SCREEN ]", SwingConstants.CENTER);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(header);
        top.add(screen);

        JButton book = new JButton("Book Selected");
        book.addActionListener(e -> bookSelected());

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(totalLabel);
        bottom.add(book);

        setLayout(new BorderLayout(10, 10));
        add(top, BorderLayout.NORTH);
        add(buildGrid(), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    // --- Helpers for treating Seat and Parking the same way ---

    /** The ID saved in Bookings.txt, e.g. "A3" for a seat or "P12" for a parking spot. */
    static String idOf(Reservable r) {
        if (r instanceof Seat seat) return seat.getSeatId();
        if (r instanceof Parking spot) return "P" + spot.getSpotNumber();
        return r.toString();
    }

    private static double priceOf(Reservable r) {
        if (r instanceof Seat seat) return seat.getPrice();
        if (r instanceof Parking spot) return spot.getPrice();
        return 0;
    }

    private static Color colorOf(Reservable r) {
        if (r instanceof Seat seat) {
            return switch (seat.getCategory()) {
                case "Luxury" -> LUXURY;
                case "Enhanced" -> ENHANCED;
                default -> BASIC;
            };
        }
        return BASIC;
    }

    /** Which row of buttons this item goes in: the seat's row letter, or every 5 parking spots. */
    private static String rowOf(Reservable r) {
        if (r instanceof Seat seat) return seat.getSeatId().substring(0, 1);
        if (r instanceof Parking spot) return String.format("%03d", (spot.getSpotNumber() - 1) / PARKING_PER_ROW);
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

    private JToggleButton makeButton(Reservable r) {
        String id = idOf(r);
        Reservable seat = r;
        JToggleButton b = new JToggleButton(id);
        b.setOpaque(true);
        b.setBorderPainted(false);       // needed on macOS for background colors to show
        b.setToolTipText(r.toString());  // Seat/Parking toString shows category and price

        Color base = colorOf(r);
        if (showing.isBooked(seat)) {
            b.setBackground(TAKEN);
            b.setEnabled(false);
        } else {
            b.setBackground(base);
            b.addActionListener(e -> {
                b.setBackground(b.isSelected() ? SELECTED : base);
                updateTotal();
            });
        }
        buttons.put(b, r);
        return b;
    }

    private List<Reservable> selected() {
        List<Reservable> chosen = new ArrayList<>();
        buttons.forEach((b, r) -> { if (b.isSelected()) chosen.add(r); });
        return chosen;
    }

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
        String name = JOptionPane.showInputDialog(this, "Your name:");
        if (name == null || name.isBlank()) return;

        List<Ticket> tickets = new ArrayList<>();
        try {
            Customer customer = system.findCustomer(name);
            if (customer == null) customer = system.createCustomer(name);

            List<String> ids = new ArrayList<>();
            double paid = 0; // may be less than the label's total: members get a discount
            for (Reservable r : chosen) {
                Ticket ticket = system.book(customer, showing, r);
                tickets.add(ticket);
                ids.add(idOf(r));
                paid += ticket.getPricePaid();
            }
            JOptionPane.showMessageDialog(this, "Booked " + String.join(", ", ids) + " for " + customer.getName()
                    + String.format("!\nTotal: $%.2f", paid));
            dispose();
        } catch (RuntimeException ex) {
            // All or nothing: undo any seats booked before the one that failed
            for (Ticket ticket : tickets) system.cancelTicket(ticket);
            JOptionPane.showMessageDialog(this, "Could not book: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
