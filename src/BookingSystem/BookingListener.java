package BookingSystem;

import BookingSystem.customer.Customer;

/** OBSERVER: lets GUI panels refresh after bookings, cancellations, food orders or membership changes. */
public interface BookingListener {
    default void ticketBooked(Ticket ticket) {
    }

    /** Also covers its food orders, which are cancelled along with it. */
    default void ticketCancelled(Ticket ticket) {
    }

    default void foodOrdered(FoodOrder order) {
    }

    default void customerCreated(Customer customer) {
    }

    default void membershipChanged(Customer customer) {
    }
}
