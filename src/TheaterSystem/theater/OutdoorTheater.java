package TheaterSystem.theater;

import TheaterSystem.food.FoodDelivery;
import TheaterSystem.food.FoodService;
import TheaterSystem.food.MenuItem;
import TheaterSystem.seating.Reservable;

import java.util.ArrayList;
import java.util.List;

/**
 * Outdoor theater: no seating options (general admission up to a set
 * capacity), food delivery only, always a double feature.
 */
public class OutdoorTheater extends Theater implements DoubleFeature {
    private final int capacity;
    private final FoodService foodService;

    public OutdoorTheater(int id, String name, String city, int capacity,
                          double deliveryFee, List<MenuItem> menu) {
        super(id, name, city);
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive, got " + capacity);
        }
        this.capacity = capacity;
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
    public int getCapacity() {
        return capacity;
    }

    @Override
    public FoodService getFoodService() {
        return foodService;
    }
}
