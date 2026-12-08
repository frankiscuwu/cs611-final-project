package TheaterSystem;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract parent of every theater type. Holds what all theaters share
 * and declares what each type must provide on its own.
 *
 * TODO (team): the UML lists a "showings" field. Showing belongs to the
 * booking-system teammate, so add it here once that class exists.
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

    /** Same code works for every theater type, thanks to polymorphism. */
    public List<Reservable> getAvailableReservables() {
        List<Reservable> available = new ArrayList<>();
        for (Reservable r : getReservables()) {
            if (!r.isReserved()) {
                available.add(r);
            }
        }
        return available;
    }

    @Override
    public String toString() {
        return getTheaterType() + " theater #" + id + ": " + name + " (" + city + ")";
    }
}
