package TheaterSystem;

import java.util.List;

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
        return List.of("Extra legroom", "Cup holder and tray");
    }
}
