package BookingSystem.customer;

/** STRATEGY: the default tier, with no discount and no luxury seats. */
public class BasicMembership implements Membership {
    public String getName() {
        return "Basic";
    }

    public double getDiscount() {
        return 0.0;
    }

    public boolean canBookLuxury() {
        return false;
    }
}
