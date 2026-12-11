package BookingSystem;

import BookingSystem.customer.Customer;
import BookingSystem.customer.Membership;
import BookingSystem.customer.PreferredMembership;
import TheaterSystem.food.FoodService;
import TheaterSystem.food.MenuItem;
import TheaterSystem.seating.LuxurySeat;
import TheaterSystem.seating.Reservable;
import TheaterSystem.theater.Theater;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Design pattern: FACADE.
 *
 * Single entry point for the GUI. It hides the loading/saving (DataLoader),
 * per-showing seat tracking (Showing), theaters, seats and food services behind
 * one small set of methods, so the GUI never has to coordinate those classes
 * itself or know how the data is stored.
 *
 * It is also the subject in the OBSERVER pattern: GUI panels register a
 * BookingListener and are told after every booking, cancellation, food order
 * or membership change.
 *
 * Theaters, menu, movies and showings are read from data/ at startup;
 * customers, tickets and food orders are read at startup and saved after every
 * change, so they survive a restart.
 *
 * Methods that change state throw IllegalArgumentException (bad input) or
 * IllegalStateException (not allowed right now) with a message that can be
 * shown to the user as-is.
 */
public class BookingSystem {
    /** Price for showings with no reservable seating (outdoor theaters). */
    public static final double GENERAL_ADMISSION_PRICE = 10.00;
    /** One-time price for upgrading a Basic customer to Preferred. */
    public static final double PREFERRED_UPGRADE_PRICE = 30.00;

    private final DataLoader data;
    private final Clock clock;
    private final List<MenuItem> menu;
    private final List<Theater> theaters;
    private final List<Movie> movies;
    private final List<Showing> showings;
    private final List<Customer> customers;
    private final List<Ticket> tickets;
    private final List<FoodOrder> foodOrders;
    private final List<BookingListener> listeners = new ArrayList<>();

    /** Reads data/ relative to the working directory, so run from the repo root. */
    public BookingSystem() {
        this(Paths.get("data"));
    }

    public BookingSystem(Path dataDir) {
        this(dataDir, Clock.systemDefaultZone());
    }

    /** The clock decides which showings have started; tests can pass a fixed one. */
    BookingSystem(Path dataDir, Clock clock) {
        this.clock = clock;
        data = new DataLoader(dataDir);
        menu = data.loadMenu();
        theaters = data.loadTheaters(menu);
        movies = data.loadMovies();
        showings = data.loadShowings(movies, theaters);
        showings.sort(Comparator.comparing(Showing::getStartTime)
                .thenComparing(s -> s.getTheater().getName()));
        customers = data.loadCustomers();
        tickets = data.loadTickets(customers, showings);
        foodOrders = data.loadFoodOrders(tickets, menu);
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    // ---- observers ----
    /** Registers a listener to be told about every change (see BookingListener). */
    public void addListener(BookingListener listener) {
        if (listener != null && !listeners.contains(listener))
            listeners.add(listener);
    }

    public void removeListener(BookingListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notifies every listener. The change is already saved by now, so a
     * listener that throws is logged and skipped rather than making the
     * caller think the change failed.
     */
    private void fire(Consumer<BookingListener> event) {
        for (BookingListener l : new ArrayList<>(listeners)) {
            try {
                event.accept(l);
            } catch (RuntimeException e) {
                System.err.println("BookingListener " + l + " failed: " + e);
            }
        }
    }

    public List<Theater> getTheaters() {
        return Collections.unmodifiableList(theaters);
    }

    public List<MenuItem> getMenu() {
        return Collections.unmodifiableList(menu);
    }

    /** Every city with a theater, sorted, for a city picker. */
    public List<String> getCities() {
        return theaters.stream().map(Theater::getCity).distinct().sorted().collect(Collectors.toList());
    }

    /** Every genre in the catalog, sorted, for a genre picker. */
    public List<String> getGenres() {
        return movies.stream().map(Movie::getGenre).distinct().sorted().collect(Collectors.toList());
    }

    // ---- search ----
    public List<Movie> getAllMovies() {
        return Collections.unmodifiableList(movies);
    }

    /**
     * One search box for the GUI: title (substring), genre and release date are
     * combined with AND, and any that is null/blank is ignored. All three empty
     * returns every movie.
     */
    public List<Movie> search(String title, String genre, LocalDate releaseDate) {
        String t = title == null ? "" : title.trim().toLowerCase();
        String g = genre == null ? "" : genre.trim();
        return movies.stream()
                .filter(m -> t.isEmpty() || m.getTitle().toLowerCase().contains(t))
                .filter(m -> g.isEmpty() || m.getGenre().equalsIgnoreCase(g))
                .filter(m -> releaseDate == null || releaseDate.equals(m.getReleaseDate()))
                .collect(Collectors.toList());
    }

    /** Case-insensitive substring match; a blank query returns every movie. */
    public List<Movie> searchByTitle(String query) {
        if (query == null || query.trim().isEmpty())
            return getAllMovies();
        String q = query.trim().toLowerCase();
        return movies.stream().filter(m -> m.getTitle().toLowerCase().contains(q)).collect(Collectors.toList());
    }

    public List<Movie> searchByGenre(String genre) {
        if (genre == null)
            return getAllMovies();
        return movies.stream().filter(m -> m.getGenre().equalsIgnoreCase(genre.trim())).collect(Collectors.toList());
    }

    public List<Movie> searchByReleaseDate(LocalDate date) {
        if (date == null)
            return getAllMovies();
        return movies.stream().filter(m -> date.equals(m.getReleaseDate())).collect(Collectors.toList());
    }

    /** Movies with at least one upcoming showing in this city (null = any city). */
    public List<Movie> getMoviesPlaying(String city) {
        return movies.stream().filter(m -> !getShowings(m, city, null).isEmpty()).collect(Collectors.toList());
    }

    /**
     * Upcoming cinemas + showtimes for a movie, earliest first. city and night
     * may be null to skip that filter. Showings that have started are left out
     * because they can't be booked.
     */
    public List<Showing> getShowings(Movie movie, String city, LocalDate night) {
        LocalDateTime now = now();
        return showings.stream()
                .filter(s -> s.features(movie))
                .filter(s -> !s.hasStarted(now))
                .filter(s -> city == null || city.equalsIgnoreCase(s.getTheater().getCity()))
                .filter(s -> night == null || s.getStartTime().toLocalDate().equals(night))
                .collect(Collectors.toList());
    }

    public List<Showing> getShowings(Movie movie) {
        LocalDateTime now = now();
        return showings.stream()
                .filter(s -> s.features(movie))
                .filter(s -> !s.hasStarted(now))
                .collect(Collectors.toList());
    }

    /**
     * Free seats/parking spots for a showing. Empty for general-admission
     * showings: check showing.hasReservableSeating() and
     * showing.getRemainingCapacity() for those.
     */
    public List<Reservable> getAvailableSeats(Showing showing) {
        return showing.getAvailableSeats();
    }

    // ---- customers ----
    public List<Customer> getCustomers() {
        return Collections.unmodifiableList(customers);
    }

    /** Returns the customer with this name (case-insensitive), or null. Names are unique. */
    public Customer findCustomer(String name) {
        if (name == null)
            return null;
        for (Customer c : customers) {
            if (c.getName().equalsIgnoreCase(name.trim()))
                return c;
        }
        return null;
    }

    /** Throws IllegalArgumentException if the name is blank or already taken. */
    public Customer createCustomer(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name can't be blank");
        }
        // Commas are stripped when saving, so compare the name as it will be stored
        String clean = name.replace(",", " ").trim().replaceAll("\\s+", " ");
        if (findCustomer(clean) != null) {
            throw new IllegalArgumentException("A customer named " + clean + " already exists");
        }
        int id = customers.stream().mapToInt(Customer::getId).max().orElse(0) + 1;
        Customer c = new Customer(id, clean);
        customers.add(c);
        try {
            data.saveCustomers(customers);
        } catch (RuntimeException e) {
            customers.remove(c);
            throw e;
        }
        fire(l -> l.customerCreated(c));
        return c;
    }

    public boolean isPreferred(Customer customer) {
        return customer.getMembership() instanceof PreferredMembership;
    }

    /**
     * Upgrades a Basic customer to Preferred and returns the price charged
     * (PREFERRED_UPGRADE_PRICE). Throws if they are already Preferred.
     */
    public double upgradeToPreferred(Customer customer) {
        if (isPreferred(customer)) {
            throw new IllegalStateException(customer.getName() + " is already a Preferred member");
        }
        Membership old = customer.getMembership();
        customer.setMembership(new PreferredMembership());
        try {
            data.saveCustomers(customers);
        } catch (RuntimeException e) {
            customer.setMembership(old);
            throw e;
        }
        fire(l -> l.membershipChanged(customer));
        return PREFERRED_UPGRADE_PRICE;
    }

    // ---- booking ----
    /** Price this customer would pay for this seat (membership discount applied). */
    public double quotePrice(Customer customer, Reservable seat) {
        return applyDiscount(customer, seat.getPrice());
    }

    /** Price this customer would pay for general admission. */
    public double quoteGeneralAdmission(Customer customer) {
        return applyDiscount(customer, GENERAL_ADMISSION_PRICE);
    }

    /** Price this customer would pay for food costing this much, before any service fee. */
    public double quoteFood(Customer customer, double basePrice) {
        return applyDiscount(customer, basePrice);
    }

    /** Books a specific seat or parking spot. */
    public Ticket book(Customer customer, Showing showing, Reservable seat) {
        if (seat == null) {
            throw new IllegalArgumentException("Choose a seat, or use book(customer, showing) for general admission");
        }
        requireNotStarted(showing);
        if (seat instanceof LuxurySeat && !customer.getMembership().canBookLuxury()) {
            throw new IllegalStateException("Luxury seats require a Preferred membership");
        }
        showing.markBooked(seat); // throws if taken
        try {
            return issueTicket(customer, showing, seat, seat.getPrice());
        } catch (RuntimeException e) {
            showing.unmarkBooked(seat);
            throw e;
        }
    }

    /**
     * Books general admission at a showing with no reservable seating (outdoor).
     */
    public Ticket book(Customer customer, Showing showing) {
        requireNotStarted(showing);
        showing.markGeneralAdmission(); // throws if assigned seating or sold out
        try {
            return issueTicket(customer, showing, null, GENERAL_ADMISSION_PRICE);
        } catch (RuntimeException e) {
            showing.unmarkGeneralAdmission();
            throw e;
        }
    }

    /**
     * Cancels a ticket before its showing starts, freeing the seat. Any food
     * ordered with the ticket is cancelled too.
     */
    public void cancelTicket(Ticket ticket) {
        if (!tickets.contains(ticket)) {
            throw new IllegalArgumentException("Ticket " + ticket.getId() + " doesn't exist or was already cancelled");
        }
        Showing s = ticket.getShowing();
        if (s.hasStarted(now())) {
            throw new IllegalStateException("Can't cancel: the showing has already started");
        }
        List<FoodOrder> orders = getFoodOrders(ticket);
        // Food orders first, so a failed save never leaves an order pointing at a missing ticket
        foodOrders.removeAll(orders);
        try {
            data.saveFoodOrders(foodOrders);
        } catch (RuntimeException e) {
            foodOrders.addAll(orders);
            throw e;
        }
        tickets.remove(ticket);
        try {
            data.saveTickets(tickets);
        } catch (RuntimeException e) {
            tickets.add(ticket);
            throw e;
        }
        if (ticket.getSeat() == null) {
            s.unmarkGeneralAdmission();
        } else {
            s.unmarkBooked(ticket.getSeat());
        }
        fire(l -> l.ticketCancelled(ticket));
    }

    public List<Ticket> getTickets(Customer customer) {
        return tickets.stream().filter(t -> t.getCustomer() == customer).collect(Collectors.toList());
    }

    /** This customer's tickets for showings that haven't ended yet, soonest first. */
    public List<Ticket> getCurrentTickets(Customer customer) {
        LocalDateTime now = now();
        return getTickets(customer).stream()
                .filter(t -> t.getShowing().getEndTime().isAfter(now))
                .sorted(Comparator.comparing(t -> t.getShowing().getStartTime()))
                .collect(Collectors.toList());
    }

    private void requireNotStarted(Showing showing) {
        if (showing.hasStarted(now())) {
            throw new IllegalStateException("This showing has already started");
        }
    }

    private static double applyDiscount(Customer customer, double basePrice) {
        return Math.round(basePrice * (1 - customer.getMembership().getDiscount()) * 100) / 100.0;
    }

    private Ticket issueTicket(Customer customer, Showing showing, Reservable seat, double basePrice) {
        int id = tickets.stream().mapToInt(Ticket::getId).max().orElse(0) + 1;
        Ticket t = new Ticket(id, customer, showing, seat, applyDiscount(customer, basePrice), now());
        tickets.add(t);
        try {
            data.saveTickets(tickets);
        } catch (RuntimeException e) {
            tickets.remove(t);
            throw e;
        }
        fire(l -> l.ticketBooked(t));
        return t;
    }

    // ---- food ----
    /** How food is served at this showing's theater (concession stand or delivery). */
    public FoodService getFoodService(Showing showing) {
        return showing.getTheater().getFoodService();
    }

    /**
     * Orders food for a ticket's showing. items maps menu item -> quantity
     * (quantities of 0 are ignored). The theater's service fee (delivery fee at
     * outdoor theaters) is added once per order. The customer's membership
     * discount comes off the food but not the service fee.
     */
    public FoodOrder orderFood(Ticket ticket, Map<MenuItem, Integer> items) {
        if (!tickets.contains(ticket)) {
            throw new IllegalArgumentException("Ticket " + ticket.getId() + " doesn't exist or was cancelled");
        }
        FoodService service = getFoodService(ticket.getShowing());
        Map<MenuItem, Integer> order = new LinkedHashMap<>();
        for (Map.Entry<MenuItem, Integer> e : items.entrySet()) {
            int qty = e.getValue() == null ? 0 : e.getValue();
            if (qty < 0) {
                throw new IllegalArgumentException("Quantity can't be negative");
            }
            if (qty == 0)
                continue;
            if (!service.getMenu().contains(e.getKey())) {
                throw new IllegalArgumentException(e.getKey().getName() + " isn't on this theater's menu");
            }
            order.put(e.getKey(), qty);
        }
        if (order.isEmpty()) {
            throw new IllegalArgumentException("Choose at least one item");
        }
        int id = foodOrders.stream().mapToInt(FoodOrder::getId).max().orElse(0) + 1;
        FoodOrder o = new FoodOrder(id, ticket, order, service.getServiceFee(),
                ticket.getCustomer().getMembership().getDiscount(), now());
        foodOrders.add(o);
        try {
            data.saveFoodOrders(foodOrders);
        } catch (RuntimeException e) {
            foodOrders.remove(o);
            throw e;
        }
        fire(l -> l.foodOrdered(o));
        return o;
    }

    public List<FoodOrder> getFoodOrders(Ticket ticket) {
        return foodOrders.stream().filter(o -> o.getTicket() == ticket).collect(Collectors.toList());
    }

    public List<FoodOrder> getFoodOrders(Customer customer) {
        List<FoodOrder> out = new ArrayList<>();
        for (FoodOrder o : foodOrders) {
            if (o.getTicket().getCustomer() == customer)
                out.add(o);
        }
        return out;
    }
}
