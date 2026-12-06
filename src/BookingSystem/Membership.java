package BookingSystem;

/**
 * A Customer *has* a Membership, so upgrading is just swapping the object.
 */
public interface Membership {
    String getName();

    double getDiscount();

    boolean canBookLuxury();
}
