package TheaterSystem;

import java.util.ArrayList;
import java.util.List;

/** Drive-in: parking spaces, a concession stand, always a double feature. */
public class DriveInTheater extends Theater implements DoubleFeature {
    private final List<Parking> parkingSpots = new ArrayList<>();
    private final FoodService foodService = new ConcessionStand();

    public DriveInTheater(int id, String name, String city, int numberOfSpots) {
        super(id, name, city);
        for (int i = 1; i <= numberOfSpots; i++) {
            parkingSpots.add(new Parking(i));
        }
    }

    public List<Parking> getParkingSpots() {
        return new ArrayList<>(parkingSpots);
    }

    @Override
    public String getTheaterType() {
        return "Drive-in";
    }

    @Override
    public List<Reservable> getReservables() {
        return new ArrayList<Reservable>(parkingSpots);
    }

    @Override
    public FoodService getFoodService() {
        return foodService;
    }
}
