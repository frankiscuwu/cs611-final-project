package TheaterSystem.seating;

import java.util.Collections;
import java.util.List;

/** Anything a customer can reserve, like a seat or parking spot. */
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
