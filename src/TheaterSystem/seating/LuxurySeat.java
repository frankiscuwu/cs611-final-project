package TheaterSystem.seating;

import java.util.Arrays;
import java.util.List;

/** Top-tier recliner, for Preferred members only. */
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

    /** Luxury seats are a Preferred-member perk. */
    @Override
    public boolean requiresPreferred() {
        return true;
    }

    @Override
    public List<String> getFacilities() {
        return Arrays.asList("Reclining seat", "First-class service at your seat", "Complimentary snack");
    }
}
