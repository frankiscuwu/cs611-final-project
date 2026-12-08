package BookingSystem;

import TheaterSystem.Reserveable;
import TheaterSystem.Theater;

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
import java.util.List;
import java.util.Map;

/**
 * Reads and writes the booking side's files in data/.
 * Format: one record per line, comma-separated, "//" lines and blank lines ignored.
 *
 *   Movies.txt     title, genre, runtime, [releaseDate yyyy-MM-dd]
 *   Showings.txt   id, theater name, yyyy-MM-dd HH:mm, movie[, second movie]
 *   Customers.txt  id, name, membership (Basic|Preferred)       -- written by save
 *   Tickets.txt    id, customerId, showingId, seatId, price, bookedAt (ISO) -- written by save
 *
 * Bad lines are skipped with a warning so one typo doesn't stop the app from starting.
 */
class BookingData {
    static final DateTimeFormatter SHOWTIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Path dir;

    BookingData(Path dir) {
        this.dir = dir;
    }

    // ---------- loading ----------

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
        for (Movie m : movies) movieByTitle.put(m.getTitle().toLowerCase(), m);
        Map<String, Theater> theaterByName = new HashMap<>();
        for (Theater t : theaters) theaterByName.put(t.getName().toLowerCase(), t);

        List<Showing> showings = new ArrayList<>();
        for (Line l : read("Showings.txt")) {
            try {
                l.requireAtLeast(4);
                int id = Integer.parseInt(l.get(0));
                Theater theater = lookup(theaterByName, l.get(1).toLowerCase(), "theater");
                LocalDateTime start = LocalDateTime.parse(l.get(2), SHOWTIME);
                Movie first = lookup(movieByTitle, l.get(3).toLowerCase(), "movie");
                if (l.size() >= 5) {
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
                        ? new PreferredMembership() : new BasicMembership();
                customers.add(new Customer(Integer.parseInt(l.get(0)), l.get(1), m));
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return customers;
    }

    /** Also re-marks each ticket's seat as booked on its showing. */
    List<Ticket> loadTickets(List<Customer> customers, List<Showing> showings) {
        Map<Integer, Customer> customerById = new HashMap<>();
        for (Customer c : customers) customerById.put(c.getId(), c);
        Map<Integer, Showing> showingById = new HashMap<>();
        for (Showing s : showings) showingById.put(s.getId(), s);

        List<Ticket> tickets = new ArrayList<>();
        for (Line l : read("Tickets.txt")) {
            try {
                l.requireAtLeast(6);
                Customer c = lookup(customerById, Integer.parseInt(l.get(1)), "customer");
                Showing s = lookup(showingById, Integer.parseInt(l.get(2)), "showing");
                Reserveable seat = findSeat(s, l.get(3));
                s.markBooked(seat);
                tickets.add(new Ticket(Integer.parseInt(l.get(0)), c, s, seat,
                        Double.parseDouble(l.get(4)), LocalDateTime.parse(l.get(5))));
            } catch (RuntimeException e) {
                l.warn(e);
            }
        }
        return tickets;
    }

    // ---------- saving ----------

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
        out.add("// id, customerId, showingId, seatId, pricePaid, bookedAt");
        for (Ticket t : tickets) {
            out.add(t.getId() + ", " + t.getCustomer().getId() + ", " + t.getShowing().getId() + ", "
                    + t.getSeat().getId() + ", " + t.getPricePaid() + ", " + t.getBookedAt());
        }
        write("Tickets.txt", out);
    }

    // ---------- helpers ----------

    private static Reserveable findSeat(Showing s, String seatId) {
        for (Reserveable seat : s.getTheater().getSeats()) {
            if (seat.getId().equalsIgnoreCase(seatId)) return seat;
        }
        throw new IllegalArgumentException("no seat " + seatId + " in " + s.getTheater().getName());
    }

    private static <K, V> V lookup(Map<K, V> map, K key, String what) {
        V v = map.get(key);
        if (v == null) throw new IllegalArgumentException("unknown " + what + " '" + key + "'");
        return v;
    }

    /** Commas would break the format, so strip them from free-text fields. */
    private static String clean(String s) {
        return s.replace(",", " ").trim();
    }

    private List<Line> read(String file) {
        Path p = dir.resolve(file);
        if (!Files.exists(p)) return Collections.emptyList();
        try {
            List<String> raw = Files.readAllLines(p, StandardCharsets.UTF_8);
            List<Line> lines = new ArrayList<>();
            for (int i = 0; i < raw.size(); i++) {
                String s = raw.get(i).trim();
                if (s.isEmpty() || s.startsWith("//")) continue;
                lines.add(new Line(file, i + 1, s));
            }
            return lines;
        } catch (IOException e) {
            throw new UncheckedIOException("could not read " + p, e);
        }   
    }

    /** Write to a temp file then move, so a crash mid-write can't leave a half-written file. */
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
            for (int i = 0; i < fields.length; i++) fields[i] = fields[i].trim();
        }

        int size() { return fields.length; }
        String get(int i) { return fields[i]; }

        void requireAtLeast(int n) {
            if (fields.length < n) throw new IllegalArgumentException("expected " + n + " fields, got " + fields.length);
        }

        void warn(RuntimeException e) {
            System.err.println("Skipping " + file + " line " + number + ": " + e.getMessage());
        }
    }
}
