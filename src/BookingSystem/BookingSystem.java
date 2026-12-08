package BookingSystem;

import BookingSystem.customer.Customer;
import BookingSystem.customer.Membership;
import BookingSystem.customer.PreferredMembership;
import TheaterSystem.food.MenuItem;
import TheaterSystem.seating.Reservable;
import TheaterSystem.theater.Theater;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Single entry point for the GUI.
 * Movies and showings are read from data/ at startup; customers and tickets are
 * read at startup and saved after every change, so bookings survive a restart.
 */
public class BookingSystem {
    /** Price for showings with no reservable seating (outdoor theaters). */
    public static final double GENERAL_ADMISSION_PRICE = 10.00;

    private final DataLoader data;
    private final List<MenuItem> menu;
    private final List<Theater> theaters;
    private final List<Movie> movies;
    private final List<Showing> showings;
    private final List<Customer> customers;
    private final List<Ticket> tickets;

    public BookingSystem() {
        this(Paths.get("data"));
    }

    public BookingSystem(Path dataDir) {
        data = new DataLoader(dataDir);
        menu = data.loadMenu();
        theaters = data.loadTheaters(menu);
        movies = data.loadMovies();
        showings = data.loadShowings(movies, theaters);
        customers = data.loadCustomers();
        tickets = data.loadTickets(customers, showings);
    }

    public List<Theater> getTheaters() {
        return Collections.unmodifiableList(theaters);
    }

    public List<MenuItem> getMenu() {
        return Collections.unmodifiableList(menu);
    }

    // ---- search ----
    public List<Movie> getAllMovies() {
        return Collections.unmodifiableList(movies);
    }

    public List<Movie> searchByTitle(String query) {
        String q = query.toLowerCase();
        return movies.stream().filter(m -> m.getTitle().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    public List<Movie> searchByGenre(String genre) {
        return movies.stream().filter(m -> m.getGenre().equalsIgnoreCase(genre)).collect(Collectors.toList());
    }

    public List<Movie> searchByReleaseDate(LocalDate date) {
        return movies.stream().filter(m -> date.equals(m.getReleaseDate())).collect(Collectors.toList());
    }

    // Cinemas + showtimes for a movie. city and night may be null to skip that
    // filter.
    public List<Showing> getShowings(Movie movie, String city, LocalDate night) {
        return showings.stream()
                .filter(s -> s.features(movie))
                .filter(s -> city == null || city.equalsIgnoreCase(s.getTheater().getCity()))
                .filter(s -> night == null || s.getStartTime().toLocalDate().equals(night))
                .collect(Collectors.toList());
    }

    public List<Reservable> getAvailableSeats(Showing showing) {
        return showing.getAvailableSeats();
    }

    // ---- customers ----
    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    /** Returns the customer with this name (case-insensitive), or null. */
    public Customer findCustomer(String name) {
        for (Customer c : customers) {
            if (c.getName().equalsIgnoreCase(name.trim()))
                return c;
        }
        return null;
    }

    public Customer createCustomer(String name) {
        int id = customers.stream().mapToInt(Customer::getId).max().orElse(0) + 1;
        Customer c = new Customer(id, name.trim());
        customers.add(c);
        data.saveCustomers(customers);
        return c;
    }

    public void upgradeToPreferred(Customer customer) {
        customer.setMembership(new PreferredMembership());
        data.saveCustomers(customers);
    }

    // ---- booking ----
    /** Books a specific seat or parking spot. */
    public Ticket book(Customer customer, Showing showing, Reservable seat) {
        if (seat == null) {
            throw new IllegalArgumentException("Choose a seat, or use book(customer, showing) for general admission");
        }
        Membership m = customer.getMembership();
        if ("luxury".equalsIgnoreCase(seat.getCategory()) && !m.canBookLuxury()) {
            throw new IllegalStateException("Luxury seats require a Preferred membership");
        }
        showing.markBooked(seat); // throws if taken
        return issueTicket(customer, showing, seat, seat.getPrice());
    }

    /**
     * Books general admission at a showing with no reservable seating (outdoor).
     */
    public Ticket book(Customer customer, Showing showing) {
        if (showing.hasReservableSeating()) {
            throw new IllegalArgumentException("This showing has assigned seating; choose a seat");
        }
        return issueTicket(customer, showing, null, GENERAL_ADMISSION_PRICE);
    }

    private Ticket issueTicket(Customer customer, Showing showing, Reservable seat, double basePrice) {
        int id = tickets.stream().mapToInt(Ticket::getId).max().orElse(0) + 1;
        double price = Math.round(basePrice * (1 - customer.getMembership().getDiscount()) * 100) / 100.0;
        Ticket t = new Ticket(id, customer, showing, seat, price, LocalDateTime.now());
        tickets.add(t);
        data.saveTickets(tickets);
        return t;
    }

    public List<Ticket> getTickets(Customer customer) {
        return tickets.stream().filter(t -> t.getCustomer() == customer).collect(Collectors.toList());
    }
}
