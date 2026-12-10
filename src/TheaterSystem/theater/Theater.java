package TheaterSystem.theater;

import TheaterSystem.food.FoodService;
import TheaterSystem.seating.Reservable;

import java.util.List;

/**
 * Abstract parent of every theater type. Holds what all theaters share
 * and declares what each type must provide on its own.
 */
public abstract class Theater {
    private final int id;
    private final String name;
    private final String city;

    protected Theater(int id, String name, String city) {
        this.id = id;
        this.name = name;
        this.city = city;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public abstract String getTheaterType();

    /** Everything a customer can reserve here (seats, parking, or nothing). */
    public abstract List<Reservable> getReservables();

    public abstract FoodService getFoodService();

    /** Most tickets one showing here can sell. By default, one per reservable. */
    public int getCapacity() {
        return getReservables().size();
    }

    @Override
    public String toString() {
        return getTheaterType() + " theater #" + id + ": " + name + " (" + city + ")";
    }
}
