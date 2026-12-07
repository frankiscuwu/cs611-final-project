package TheaterSystem;

import java.util.List;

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
        return List.of("Standard seat");
    }
}
