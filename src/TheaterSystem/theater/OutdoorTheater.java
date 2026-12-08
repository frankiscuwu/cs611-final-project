package TheaterSystem.theater;

import TheaterSystem.food.FoodDelivery;
import TheaterSystem.food.FoodService;
import TheaterSystem.food.MenuItem;
import TheaterSystem.seating.Reservable;

import java.util.ArrayList;
import java.util.List;

/**
 * Outdoor theater: no seating options, food delivery only,
 * always a double feature.
 */
public class OutdoorTheater extends Theater implements DoubleFeature {
    private final FoodService foodService;

    public OutdoorTheater(int id, String name, String city, double deliveryFee,
                          List<MenuItem> menu) {
        super(id, name, city);
        this.foodService = new FoodDelivery(deliveryFee, menu);
    }

    @Override
    public String getTheaterType() {
        return "Outdoor";
    }

    @Override
    public List<Reservable> getReservables() {
        return new ArrayList<>();   // nothing to reserve: no seating options
    }

    @Override
    public FoodService getFoodService() {
        return foodService;
    }
}
