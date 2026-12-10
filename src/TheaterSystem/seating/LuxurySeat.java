package TheaterSystem.seating;

import java.util.Arrays;
import java.util.List;

public class LuxurySeat extends Seat {
    public LuxurySeat(String seatId) {
        super(seatId);
    }

    @Override
    public String getCategory() {
        return "Luxury";
    }

    @Override
    public double getPrice() {
        return 25.00;
    }

    @Override
    public List<String> getFacilities() {
        return Arrays.asList("Reclining seat", "First-class service at your seat", "Complimentary snack");
    }
}
