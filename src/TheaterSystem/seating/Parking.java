package TheaterSystem.seating;

import java.util.Arrays;
import java.util.List;

/**
 * A parking space at a drive-in theater. It is not a Seat, but it can be
 * reserved, so it implements Reservable directly.
 */
public class Parking implements Reservable {
    private static final double PRICE_PER_CAR = 20.00;

    private final int spotNumber;

    public Parking(int spotNumber) {
        this.spotNumber = spotNumber;
    }

    public int getSpotNumber() {
        return spotNumber;
    }

    @Override
    public String getId() {
        return "P" + spotNumber;
    }

    @Override
    public double getPrice() {
        return PRICE_PER_CAR;
    }

    @Override
    public String getCategory() {
        return "Parking";
    }

    @Override
    public List<String> getFacilities() {
        return Arrays.asList("One car", "Audio over FM radio");
    }

    @Override
    public String describe() {
        return "Parking spot " + getId();
    }

    @Override
    public String toString() {
        return "Parking spot " + spotNumber
                + String.format(" ($%.2f)", PRICE_PER_CAR);
    }
}
