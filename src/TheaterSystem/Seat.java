package TheaterSystem;

import java.util.List;

/**
 * Abstract parent of all indoor seats. It holds what every seat shares
 * (id and reserved status) and forces each seat type to supply its own
 * category, price and facilities.
 */
public abstract class Seat implements Reservable {
    private final String seatId;      // e.g. "A1"
    private boolean reserved;

    protected Seat(String seatId) {
        this.seatId = seatId;
        this.reserved = false;
    }

    public String getSeatId() {
        return seatId;
    }

    @Override
    public boolean isReserved() {
        return reserved;
    }

    @Override
    public boolean reserve() {
        if (reserved) {
            return false;   // no double booking
        }
        reserved = true;
        return true;
    }

    @Override
    public void release() {
        reserved = false;
    }

    // Each seat type must answer these differently
    public abstract String getCategory();

    public abstract double getPrice();

    public abstract List<String> getFacilities();

    @Override
    public String toString() {
        return getCategory() + " seat " + seatId
                + String.format(" ($%.2f)", getPrice())
                + (reserved ? " [reserved]" : " [available]");
    }
}
