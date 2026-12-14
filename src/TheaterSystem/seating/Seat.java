package TheaterSystem.seating;

import java.util.List;

/**
 * Abstract parent of all indoor seats. It holds what every seat shares
 * (its id) and forces each seat type to supply its own
 * category, price and facilities.
 */
public abstract class Seat implements Reservable {
    private final String seatId;      // e.g. "A1"

    protected Seat(String seatId) {
        this.seatId = seatId;
    }

    public String getSeatId() {
        return seatId;
    }

    @Override
    public String getId() {
        return seatId;
    }

    // Each seat type must answer these differently
    @Override
    public abstract String getCategory();

    @Override
    public abstract double getPrice();

    @Override
    public abstract List<String> getFacilities();

    @Override
    public String describe() {
        return getCategory() + " seat " + seatId;
    }

    @Override
    public String toString() {
        return getCategory() + " seat " + seatId
                + String.format(" ($%.2f)", getPrice());
    }
}
