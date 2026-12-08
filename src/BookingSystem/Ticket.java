package BookingSystem;

import TheaterSystem.Reserveable;

import java.time.LocalDateTime;

public class Ticket {
    private final int id;
    private final Customer customer;
    private final Showing showing;
    private final Reserveable seat;
    private final double pricePaid;
    private final LocalDateTime bookedAt;

    public Ticket(int id, Customer customer, Showing showing, Reserveable seat,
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

    public Reserveable getSeat() {
        return seat;
    }

    public double getPricePaid() {
        return pricePaid;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }
}
