package TheaterSystem;

// STUB for BookingSystem to compile against -- Jiya owns this; replace freely
// as long as getId/getName/getCity stay.
public abstract class Theater {
    protected int id;
    protected String name;
    protected String city;

    protected Theater(int id, String name, String city) {
        this.id = id;
        this.name = name;
        this.city = city;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }

    // Seats physically in this theater. Availability is tracked per Showing, not here.
    public abstract java.util.List<Reserveable> getSeats();
}
