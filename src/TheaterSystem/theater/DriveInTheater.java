package TheaterSystem.theater;

import TheaterSystem.food.ConcessionStand;
import TheaterSystem.food.FoodService;
import TheaterSystem.food.MenuItem;
import TheaterSystem.seating.Parking;
import TheaterSystem.seating.Reservable;

import java.util.ArrayList;
import java.util.List;

/** Drive-in: parking spaces, a concession stand, always a double feature. */
public class DriveInTheater extends Theater implements DoubleFeature {
    private final List<Parking> parkingSpots = new ArrayList<>();
    private final FoodService foodService;

    public DriveInTheater(int id, String name, String city, int numberOfSpots,
                          List<MenuItem> menu) {
        super(id, name, city);
        this.foodService = new ConcessionStand(menu);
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
