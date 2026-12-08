package BookingSystem;

import BookingSystem.customer.Customer;
import TheaterSystem.seating.Reservable;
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
}
