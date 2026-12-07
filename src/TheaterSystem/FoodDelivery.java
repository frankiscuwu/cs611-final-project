package TheaterSystem;

import java.util.List;

/** Food delivered to the customer's spot (outdoor theaters only). */
public class FoodDelivery implements FoodService {
    private final double deliveryFee;
    private final List<String> menu;

    public FoodDelivery(double deliveryFee) {
        this.deliveryFee = deliveryFee;
        this.menu = List.of("Popcorn", "Soda", "Pizza slice", "Hot dog");
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    @Override
    public String describeService() {
        return String.format("Food delivery to your spot (fee $%.2f)", deliveryFee);
    }

    @Override
    public List<String> getMenu() {
        return menu;
    }
}
