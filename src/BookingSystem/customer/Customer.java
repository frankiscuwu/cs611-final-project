package BookingSystem.customer;

public class Customer {
    private final int id;
    private final String name;
    private Membership membership;

    public Customer(int id, String name) {
        this(id, name, new BasicMembership());
    }

    public Customer(int id, String name, Membership membership) {
        this.id = id;
        this.name = name;
        this.membership = membership;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = membership;
    }

    @Override
    public String toString() {
        return name + " (" + membership.getName() + ")";
    }
}
