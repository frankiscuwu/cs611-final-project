package TheaterSystem.seating;

/**
 * Contract for anything a customer can reserve (a seat, a parking spot).
 * Unrelated classes can share this ability, which is why it is an interface.
 *
 * Whether it is booked is NOT stored here: the same seat object is shared by
 * every showing in a theater, so BookingSystem.Showing tracks bookings per showing.
 */
public interface Reservable {
    /** Stable id within its theater, e.g. "A3" or "P12". Tickets.txt stores it. */
    String getId();

    double getPrice();

    /** e.g. "Luxury", "Enhanced", "Basic", "Parking". */
    String getCategory();
}
