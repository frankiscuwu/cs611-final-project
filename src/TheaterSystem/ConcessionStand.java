package TheaterSystem;

import java.util.List;

/** Food counter inside the theater grounds (indoor and drive-in). */
public class ConcessionStand implements FoodService {
    private final List<String> menu;

    public ConcessionStand() {
        this(List.of("Popcorn", "Soda", "Candy", "Nachos"));
    }

    public ConcessionStand(List<String> menu) {
        this.menu = List.copyOf(menu);
    }

    @Override
    public String describeService() {
        return "Concession stand: order at the counter";
    }

    @Override
    public List<String> getMenu() {
        return menu;
    }
}
