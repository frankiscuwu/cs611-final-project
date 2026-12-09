package BookingSystem;

import BookingSystem.customer.Customer;

/**
 * Design pattern: OBSERVER.
 *
 * BookingSystem is the subject; GUI panels are the observers. A panel
 * registers once with BookingSystem.addListener(...) and is told after every
 * change, so it can refresh itself. The code that made the change (e.g. a
 * "Book" button) doesn't need to know which other panels show that data.
 *
 * Events fire only after the change has been saved. Every method has an empty
 * default, so a listener only overrides the events it cares about.
 */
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
