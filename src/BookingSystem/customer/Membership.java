package BookingSystem.customer;

/** STRATEGY: a membership tier's pricing and booking rules; swappable at runtime. */
public interface Membership {
    String getName();

    double getDiscount();

    boolean canBookLuxury();
}
