package BookingSystem.customer;

/**
 * Design pattern: FACTORY.
 *
 * Turns a saved membership name ("Basic", "Preferred") back into the matching
 * Membership object. The name written to Customers.txt comes from
 * Membership.getName(), so the two stay in sync through this class.
 */
public final class MembershipFactory {
    private MembershipFactory() {
    }

    /** @throws IllegalArgumentException for an unknown membership name */
    public static Membership fromName(String name) {
        switch (name.trim().toLowerCase()) {
            case "basic":
                return new BasicMembership();
            case "preferred":
                return new PreferredMembership();
            default:
                throw new IllegalArgumentException("unknown membership '" + name + "'");
        }
    }
}
