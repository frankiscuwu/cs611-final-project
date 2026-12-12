package BookingSystem;

import BookingSystem.customer.Customer;
import TheaterSystem.seating.Parking;
import TheaterSystem.seating.Reservable;
import TheaterSystem.seating.Seat;
import java.time.LocalDateTime;

public class Ticket {
    private final int id;
    private final Customer customer;
    private final Showing showing;
    private final Reservable seat;
    private final double pricePaid;
    private final LocalDateTime bookedAt;

    public Ticket(int id, Customer customer, Showing showing, Reservable seat,
            double pricePaid, LocalDateTime bookedAt) {
        this.id = id;
        this.customer = customer;
        this.showing = showing;
        this.seat = seat;
        this.pricePaid = pricePaid;
        this.bookedAt = bookedAt;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Showing getShowing() {
        return showing;
    }

    /** null for general-admission tickets (theaters with nothing to reserve). */
    public Reservable getSeat() {
        return seat;
    }

    public double getPricePaid() {
        return pricePaid;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    /** Where the customer sits or parks, e.g. "Luxury seat A3". */
    public String getSeatDescription() {
        // Not seat.toString(): that shows the seat's full price, not what was paid
        if (seat == null) {
            return "General admission";
        } else if (seat instanceof Seat) {
            return seat.getCategory() + " seat " + seat.getId();
        } else if (seat instanceof Parking) {
            return "Parking spot " + seat.getId();
        }
        return seat.getCategory() + " " + seat.getId();
    }

    /** e.g. "#12 Dune: Part Two at AMC BOSTON, 2026-12-06 17:30, Luxury seat A3 ($22.50)" */
    @Override
    public String toString() {
        return String.format("#%d %s, %s ($%.2f)", id, showing, getSeatDescription(), pricePaid);
    }
}
