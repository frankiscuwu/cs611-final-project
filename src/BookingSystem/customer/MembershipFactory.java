package BookingSystem.customer;

/** FACTORY: turns a saved membership name back into a Membership. */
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
