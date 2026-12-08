package BookingSystem.customer;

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
