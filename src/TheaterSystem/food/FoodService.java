package TheaterSystem.food;

import java.util.List;

/**
 * Contract for the way a theater serves food. Concession stands and
 * food delivery do this very differently but offer the same basics.
 */
public interface FoodService {
    String describeService();

    List<MenuItem> getMenu();
}
