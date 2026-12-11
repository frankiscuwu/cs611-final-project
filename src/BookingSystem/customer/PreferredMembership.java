package BookingSystem.customer;

/** STRATEGY: the paid upgrade, with 10% off tickets and food, and access to luxury seats. */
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
