package TheaterSystem.food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** STRATEGY: food delivered to the customer's spot (outdoor theaters only). */
public class FoodDelivery implements FoodService {
    private final double deliveryFee;
    private final List<MenuItem> menu;

    public FoodDelivery(double deliveryFee, List<MenuItem> menu) {
        this.deliveryFee = deliveryFee;
        this.menu = Collections.unmodifiableList(new ArrayList<>(menu));
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    @Override
    public double getServiceFee() {
        return deliveryFee;
    }

    @Override
    public String describeService() {
        return String.format("Food delivery to your spot (fee $%.2f)", deliveryFee);
    }

    @Override
    public List<MenuItem> getMenu() {
        return menu;
    }
}
