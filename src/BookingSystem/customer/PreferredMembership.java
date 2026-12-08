package BookingSystem.customer;

public class PreferredMembership implements Membership {
    @Override
    public String getName() {
        return "Preferred";
    }

    @Override
    public double getDiscount() {
        return 0.10;
    }

    @Override
    public boolean canBookLuxury() {
        return true;
    }
}
