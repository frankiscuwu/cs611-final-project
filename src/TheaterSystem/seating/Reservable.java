package TheaterSystem.seating;

import java.util.Collections;
import java.util.List;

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

    /** Where the customer sits or parks, e.g. "Luxury seat A3" or "Parking spot P12". */
    default String describe() {
        return getCategory() + " " + getId();
    }

    /** True if only members who can book luxury (Preferred) may reserve it. */
    default boolean requiresPreferred() {
        return false;
    }

    /** What comes with it, e.g. "Reclining seat". Empty unless a type says otherwise. */
    default List<String> getFacilities() {
        return Collections.emptyList();
    }
}
