package TheaterSystem.food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** STRATEGY: food counter inside the theater grounds (indoor and drive-in). */
public class ConcessionStand implements FoodService {
    private final List<MenuItem> menu;

    public ConcessionStand(List<MenuItem> menu) {
        this.menu = Collections.unmodifiableList(new ArrayList<>(menu));
    }

    @Override
    public String describeService() {
        return "Concession stand: order at the counter";
    }

    @Override
    public List<MenuItem> getMenu() {
        return menu;
    }
}
