package BookingSystem.customer;

/**
 * A Customer *has* a Membership.
 */
public interface Membership {
    String getName();

    double getDiscount();

    boolean canBookLuxury();
}
