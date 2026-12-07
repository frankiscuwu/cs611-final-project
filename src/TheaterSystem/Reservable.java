package TheaterSystem;

/**
 * Contract for anything a customer can reserve (a seat, a parking spot).
 * Unrelated classes can share this ability, which is why it is an interface.
 */
public interface Reservable {
    boolean isReserved();

    /** @return true if the reservation worked, false if it was already taken */
    boolean reserve();

    /** Cancels a reservation. */
    void release();
}
