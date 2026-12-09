package BookingSystem.customer;

/**
 * Design pattern: STRATEGY.
 *
 * A Customer *has* a Membership, and the membership decides the pricing and
 * booking rules (discount, luxury access). BookingSystem just asks the
 * customer's membership instead of checking which kind of customer it is.
 *
 * Because it is a field rather than a Customer subclass, upgrading swaps the
 * strategy at runtime (Customer.setMembership) and the same Customer object,
 * with its id and tickets, stays in place. Adding a new tier means adding a
 * new Membership class, without touching Customer or BookingSystem.
 */
public interface Membership {
    String getName();

    double getDiscount();

    boolean canBookLuxury();
}
