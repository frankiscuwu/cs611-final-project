package TheaterSystem.food;

import java.util.List;

/** STRATEGY: how a theater serves food (menu and service fee). */
public interface FoodService {
    String describeService();

    List<MenuItem> getMenu();

    /** Flat fee added to every food order (e.g. delivery). None by default. */
    default double getServiceFee() {
        return 0.0;
    }
}
