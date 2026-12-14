package TheaterSystem.seating;

import java.util.Arrays;
import java.util.List;

/** Mid-tier seat with extra legroom. */
public class EnhancedSeat extends Seat {
    public EnhancedSeat(String seatId) {
        super(seatId);
    }

    @Override
    public String getCategory() {
        return "Enhanced";
    }

    @Override
    public double getPrice() {
        return 18.00;
    }

    @Override
    public List<String> getFacilities() {
        return Arrays.asList("Extra legroom", "Cup holder and tray");
    }
}
