package TheaterSystem.food;

import java.util.List;

/**
 * Design pattern: STRATEGY.
 *
 * Contract for the way a theater serves food. Concession stands and
 * food delivery do this very differently but offer the same basics.
 * Each Theater picks its strategy (indoor/drive-in: ConcessionStand,
 * outdoor: FoodDelivery), and BookingSystem.orderFood works with any of them
 * through this interface, e.g. getServiceFee() adds the delivery fee without
 * checking the theater type.
 */
public interface FoodService {
    String describeService();

    List<MenuItem> getMenu();

    /** Flat fee added to every food order (e.g. delivery). None by default. */
    default double getServiceFee() {
        return 0.0;
    }
}
