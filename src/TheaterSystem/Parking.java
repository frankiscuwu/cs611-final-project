package TheaterSystem;

/**
 * A parking space at a drive-in theater. It is not a Seat, but it can be
 * reserved, so it implements Reservable directly.
 */
public class Parking implements Reservable {
    private static final double PRICE_PER_CAR = 20.00;

    private final int spotNumber;
    private boolean reserved;

    public Parking(int spotNumber) {
        this.spotNumber = spotNumber;
        this.reserved = false;
    }

    public int getSpotNumber() {
        return spotNumber;
    }

    public double getPrice() {
        return PRICE_PER_CAR;
    }

    @Override
    public boolean isReserved() {
        return reserved;
    }

    @Override
    public boolean reserve() {
        if (reserved) {
            return false;
        }
        reserved = true;
        return true;
    }

    @Override
    public void release() {
        reserved = false;
    }

    @Override
    public String toString() {
        return "Parking spot " + spotNumber
                + String.format(" ($%.2f)", PRICE_PER_CAR)
                + (reserved ? " [reserved]" : " [available]");
    }
}
