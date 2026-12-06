package BookingSystem;

public class BasicMembership implements Membership {
    @Override
    public String getName() {
        return "Basic";
    }

    @Override
    public double getDiscount() {
        return 0.0;
    }

    @Override
    public boolean canBookLuxury() {
        return false;
    }
}
