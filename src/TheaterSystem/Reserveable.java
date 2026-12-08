package TheaterSystem;

// STUB for BookingSystem to compile against -- Jiya owns this.
// Note: no isReserved()/reserve() here on purpose; the same seat is shared by
// every showing in a theater, so BookingSystem.Showing tracks what's booked.
public interface Reserveable {
    String getId();       // e.g. "A3" or "Parking-12"
    double getPrice();
    String getCategory(); // "luxury", "enhanced", "basic", "parking", "lawn" (see data/Seats.txt)
}
