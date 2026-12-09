package BookingSystem;

import BookingSystem.customer.BasicMembership;
import BookingSystem.customer.Customer;
import BookingSystem.customer.Membership;
import BookingSystem.customer.PreferredMembership;
import TheaterSystem.food.MenuItem;
import TheaterSystem.seating.Reservable;
import TheaterSystem.theater.DoubleFeature;
import TheaterSystem.theater.DriveInTheater;
import TheaterSystem.theater.IndoorTheater;
import TheaterSystem.theater.OutdoorTheater;
import TheaterSystem.theater.Theater;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes every data file in data/.
 * Format: one record per line, comma-separated, "//" lines and blank lines
 * ignored.
 *
 * Food_and_Drinks.txt name, food|drink, price
 * Theaters.txt name, type, city, then by type:
 *   indoor, rows, seatsPerRow | outdoor, capacity, deliveryFee | drive-in, spots
 * Movies.txt title, genre, runtime, [releaseDate yyyy-MM-dd]
 * Showings.txt id, theater name, yyyy-MM-dd HH:mm, movie[, second movie]
 * Customers.txt id, name, membership (Basic|Preferred) -- written by save
 * Tickets.txt id, customerId, showingId, seatId (blank = general admission),
 * price, bookedAt (ISO) -- written by save
 * FoodOrders.txt id, ticketId, items (name x qty; ...), serviceFee, orderedAt (ISO)
 * -- written by save
 *
 * Bad lines are skipped with a warning so one typo doesn't stop the app from
 * starting.
 */
class DataLoader {
    static final DateTimeFormatter SHOWTIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Path dir;

    DataLoader(Path dir) {
        this.dir = dir;
    }

    // ---------- loading ----------

    List<MenuItem> loadMenu() {
        List<MenuItem> menu = new ArrayList<>();
        for (Line l : read("Food_and_Drinks.txt")) {
            try {
                l.requireAtLeast(3);
                menu.add(new MenuItem(l.get(0), l.get(1).toLowerCase(), Double.parseDouble(l.get(2))));
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return menu;
    }

    List<Theater> loadTheaters(List<MenuItem> menu) {
        List<Theater> theaters = new ArrayList<>();
        for (Line l : read("Theaters.txt")) {
            try {
                l.requireAtLeast(3);
                int id = theaters.size() + 1;
                String name = l.get(0);
                String city = l.get(2);
                // One place decides which class a type string becomes
                switch (l.get(1).toLowerCase()) {
                    case "indoor":
                        l.requireAtLeast(5);
                        theaters.add(new IndoorTheater(id, name, city,
                                Integer.parseInt(l.get(3)), Integer.parseInt(l.get(4)), menu));
                        break;
                    case "outdoor":
                        l.requireAtLeast(5);
                        theaters.add(new OutdoorTheater(id, name, city,
                                Integer.parseInt(l.get(3)), Double.parseDouble(l.get(4)), menu));
                        break;
                    case "drive-in":
                    case "drive-ins":
                        l.requireAtLeast(4);
                        theaters.add(new DriveInTheater(id, name, city, Integer.parseInt(l.get(3)), menu));
                        break;
                    default:
                        throw new IllegalArgumentException("unknown theater type '" + l.get(1) + "'");
                }
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return theaters;
    }

    List<Movie> loadMovies() {
        List<Movie> movies = new ArrayList<>();
        for (Line l : read("Movies.txt")) {
            try {
                l.requireAtLeast(3);
                LocalDate release = l.size() >= 4 ? LocalDate.parse(l.get(3)) : null;
                movies.add(new Movie(movies.size() + 1, l.get(0), l.get(1), Integer.parseInt(l.get(2)), release));
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return movies;
    }

    List<Showing> loadShowings(List<Movie> movies, List<Theater> theaters) {
        Map<String, Movie> movieByTitle = new HashMap<>();
        for (Movie m : movies)
            movieByTitle.put(m.getTitle().toLowerCase(), m);
        Map<String, Theater> theaterByName = new HashMap<>();
        for (Theater t : theaters)
            theaterByName.put(t.getName().toLowerCase(), t);

        List<Showing> showings = new ArrayList<>();
        for (Line l : read("Showings.txt")) {
            try {
                l.requireAtLeast(4);
                int id = Integer.parseInt(l.get(0));
                Theater theater = lookup(theaterByName, l.get(1).toLowerCase(), "theater");
                LocalDateTime start = LocalDateTime.parse(l.get(2), SHOWTIME);
                Movie first = lookup(movieByTitle, l.get(3).toLowerCase(), "movie");
                // Outdoor and drive-in theaters always show a double feature; indoor never does
                boolean needsDouble = theater instanceof DoubleFeature;
                boolean isDouble = l.size() >= 5;
                if (needsDouble != isDouble) {
                    throw new IllegalArgumentException(theater.getName()
                            + (needsDouble ? " only shows double features" : " does not show double features"));
                }
                if (isDouble) {
                    Movie second = lookup(movieByTitle, l.get(4).toLowerCase(), "movie");
                    showings.add(new DoubleShowing(id, first, second, start, theater));
                } else {
                    showings.add(new Showing(id, first, start, theater));
                }
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return showings;
    }

    List<Customer> loadCustomers() {
        List<Customer> customers = new ArrayList<>();
        for (Line l : read("Customers.txt")) {
            try {
                l.requireAtLeast(3);
                Membership m = l.get(2).equalsIgnoreCase("Preferred")
                        ? new PreferredMembership()
                        : new BasicMembership();
                customers.add(new Customer(Integer.parseInt(l.get(0)), l.get(1), m));
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return customers;
    }

    /** Also re-marks each ticket's seat (or general-admission spot) as taken on its showing. */
    List<Ticket> loadTickets(List<Customer> customers, List<Showing> showings) {
        Map<Integer, Customer> customerById = new HashMap<>();
        for (Customer c : customers)
            customerById.put(c.getId(), c);
        Map<Integer, Showing> showingById = new HashMap<>();
        for (Showing s : showings)
            showingById.put(s.getId(), s);

        List<Ticket> tickets = new ArrayList<>();
        for (Line l : read("Tickets.txt")) {
            try {
                l.requireAtLeast(6);
                Customer c = lookup(customerById, Integer.parseInt(l.get(1)), "customer");
                Showing s = lookup(showingById, Integer.parseInt(l.get(2)), "showing");
                Reservable seat = null; // null = general admission (outdoor)
                if (s.hasReservableSeating()) {
                    seat = findSeat(s, l.get(3));
                    s.markBooked(seat);
                } else {
                    s.markGeneralAdmission();
                }
                tickets.add(new Ticket(Integer.parseInt(l.get(0)), c, s, seat,
                        Double.parseDouble(l.get(4)), LocalDateTime.parse(l.get(5))));
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return tickets;
    }

    List<FoodOrder> loadFoodOrders(List<Ticket> tickets, List<MenuItem> menu) {
        Map<Integer, Ticket> ticketById = new HashMap<>();
        for (Ticket t : tickets)
            ticketById.put(t.getId(), t);
        Map<String, MenuItem> itemByName = new HashMap<>();
        for (MenuItem m : menu)
            itemByName.put(m.getName().toLowerCase(), m);

        List<FoodOrder> orders = new ArrayList<>();
        for (Line l : read("FoodOrders.txt")) {
            try {
                l.requireAtLeast(5);
                Ticket t = lookup(ticketById, Integer.parseInt(l.get(1)), "ticket");
                Map<MenuItem, Integer> items = new LinkedHashMap<>();
                for (String part : l.get(2).split(";")) {
                    part = part.trim();
                    int x = part.lastIndexOf(" x");
                    if (x < 0)
                        throw new IllegalArgumentException("bad item '" + part + "', expected 'name x qty'");
                    MenuItem item = lookup(itemByName, part.substring(0, x).trim().toLowerCase(), "menu item");
                    items.merge(item, Integer.parseInt(part.substring(x + 2).trim()), Integer::sum);
                }
                orders.add(new FoodOrder(Integer.parseInt(l.get(0)), t, items,
                        Double.parseDouble(l.get(3)), LocalDateTime.parse(l.get(4))));
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return orders;
    }

    void saveCustomers(List<Customer> customers) {
        List<String> out = new ArrayList<>();
        out.add("// id, name, membership");
        for (Customer c : customers) {
            out.add(c.getId() + ", " + clean(c.getName()) + ", " + c.getMembership().getName());
        }
        write("Customers.txt", out);
    }

    void saveTickets(List<Ticket> tickets) {
        List<String> out = new ArrayList<>();
        out.add("// id, customerId, showingId, seatId (blank = general admission), pricePaid, bookedAt");
        for (Ticket t : tickets) {
            out.add(t.getId() + ", " + t.getCustomer().getId() + ", " + t.getShowing().getId() + ", "
                    + (t.getSeat() == null ? "" : t.getSeat().getId()) + ", " + t.getPricePaid() + ", "
                    + t.getBookedAt());
        }
        write("Tickets.txt", out);
    }

    void saveFoodOrders(List<FoodOrder> orders) {
        List<String> out = new ArrayList<>();
        out.add("// id, ticketId, items (name x qty; ...), serviceFee, orderedAt");
        for (FoodOrder o : orders) {
            List<String> items = new ArrayList<>();
            for (Map.Entry<MenuItem, Integer> e : o.getItems().entrySet()) {
                items.add(clean(e.getKey().getName()) + " x" + e.getValue());
            }
            out.add(o.getId() + ", " + o.getTicket().getId() + ", " + String.join("; ", items) + ", "
                    + o.getServiceFee() + ", " + o.getOrderedAt());
        }
        write("FoodOrders.txt", out);
    }

    private static Reservable findSeat(Showing s, String seatId) {
        for (Reservable seat : s.getTheater().getReservables()) {
            if (seat.getId().equalsIgnoreCase(seatId))
                return seat;
        }
        throw new IllegalArgumentException("no seat " + seatId + " in " + s.getTheater().getName());
    }

    private static <K, V> V lookup(Map<K, V> map, K key, String what) {
        V v = map.get(key);
        if (v == null)
            throw new IllegalArgumentException("unknown " + what + " '" + key + "'");
        return v;
    }

    /** Commas would break the format, so strip them from free-text fields. */
    private static String clean(String s) {
        return s.replace(",", " ").trim();
    }

    private List<Line> read(String file) {
        Path p = dir.resolve(file);
        if (!Files.exists(p))
            return Collections.emptyList();
        try {
            List<String> raw = Files.readAllLines(p, StandardCharsets.UTF_8);
            List<Line> lines = new ArrayList<>();
            for (int i = 0; i < raw.size(); i++) {
                String s = raw.get(i).trim();
                if (s.isEmpty() || s.startsWith("//"))
                    continue;
                lines.add(new Line(file, i + 1, s));
            }
            return lines;
        } catch (IOException e) {
            throw new UncheckedIOException("could not read " + p, e);
        }
    }

    /**
     * Write to a temp file then move, so a crash mid-write can't leave a
     * half-written file.
     */
    private void write(String file, List<String> lines) {
        try {
            Files.createDirectories(dir);
            Path tmp = dir.resolve(file + ".tmp");
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            Files.move(tmp, dir.resolve(file), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("could not write " + file, e);
        }
    }

    private static class Line {
        final String file;
        final int number;
        final String[] fields;

        Line(String file, int number, String text) {
            this.file = file;
            this.number = number;
            this.fields = text.split(",");
            for (int i = 0; i < fields.length; i++)
                fields[i] = fields[i].trim();
        }

        int size() {
            return fields.length;
        }

        String get(int i) {
            return fields[i];
        }

        void requireAtLeast(int n) {
            if (fields.length < n)
                throw new IllegalArgumentException("expected " + n + " fields, got " + fields.length);
        }

        void warn(RuntimeException e) {
            System.err.println("Skipping " + file + " line " + number + ": " + e.getMessage());
        }
    }
}
