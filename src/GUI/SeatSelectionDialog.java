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

// gold = luxury
// blue = enhanced
// gray = basic
public class SeatSelectionDialog extends JDialog {

    private static final Color LUXURY = new Color(240, 200, 90); // gold
    private static final Color ENHANCED = new Color(150, 190, 240); // blue
    private static final Color BASIC = new Color(220, 220, 220); // gray
    private static final int PARKING_PER_ROW = 5;

    private final BookingSystem system;
    private final Showing showing;
    private final Map<JToggleButton, Reservable> buttons = new LinkedHashMap<>(); // maps seat selection to something that can be reserved.
    private final JTextField nameField = new JTextField(15); 
    private final JLabel totalLabel = new JLabel("Total: $0.00", SwingConstants.CENTER);

    public SeatSelectionDialog(JFrame owner, BookingSystem system, Showing showing) {
        super(owner, "Book — " + showing.getMovie().getTitle(), true);
        this.system = system;
        this.showing = showing;

        JLabel header = new JLabel(showing.getTheater().getName() + "  |  "
                + showing.getStartTime() + " " + showing.getEndTime(), SwingConstants.CENTER);
        JLabel screen = new JLabel("[ SCREEN ]", SwingConstants.CENTER);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(header);
        top.add(screen);

        JButton book = new JButton("Book Selected");
        Theme.primary(book);
        book.addActionListener(e -> bookSelected());

        JPanel bookRow = new JPanel(new FlowLayout(FlowLayout.CENTER)); // keeps the button its natural width
        bookRow.add(new JLabel("Your name:"));
        bookRow.add(nameField);
        bookRow.add(book);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(totalLabel, BorderLayout.NORTH);
        bottom.add(bookRow, BorderLayout.CENTER);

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

    private JToggleButton makeButton(Reservable r) {
        String id = idOf(r);
        Reservable seat = r;
        JToggleButton b = new JToggleButton(id);
        b.setToolTipText(r.toString());  // Seat/Parking toString shows category and price

        if (showing.isBooked(seat)) {
            b.setEnabled(false); // Theme colors disabled seats as taken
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
        String name = nameField.getText();
        if (name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your name.");
            return;
        }

        List<Ticket> tickets = new ArrayList<>();
        try {
            Customer customer = system.findCustomer(name);
            if (customer == null) customer = system.createCustomer(name);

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
}
