package TheaterSystem.seating;

import java.util.Arrays;
import java.util.List;

/** Standard seat at the lowest price. */
public class BasicSeat extends Seat {
    public BasicSeat(String seatId) {
        super(seatId);
    }

    @Override
    public String getCategory() {
        return "Basic";
    }

    @Override
    public double getPrice() {
        return 12.00;
    }

    @Override
    public List<String> getFacilities() {
        return Arrays.asList("Standard seat");
    }
}
