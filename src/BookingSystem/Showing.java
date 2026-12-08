package BookingSystem;

import TheaterSystem.seating.Reservable;
import TheaterSystem.theater.Theater;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Showing {
    protected final int id;
    protected final List<Movie> movies;
    protected final LocalDateTime startTime;
    protected final Theater theater;
    private final Set<Reservable> bookedSeats = new HashSet<>();

    public Showing(int id, Movie movie, LocalDateTime startTime, Theater theater) {
        this(id, Collections.singletonList(movie), startTime, theater);
    }

    protected Showing(int id, List<Movie> movies, LocalDateTime startTime, Theater theater) {
        this.id = id;
        this.movies = Collections.unmodifiableList(new ArrayList<>(movies));
        this.startTime = startTime;
        this.theater = theater;
    }

    public int getId() {
        return id;
    }

    public Movie getMovie() {
        return movies.get(0);
    }

    public List<Movie> getMovies() {
        return movies;
    }

    public boolean features(Movie m) {
        return movies.contains(m);
    }

    public Theater getTheater() {
        return theater;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    /**
     * False for theaters with nothing to reserve (outdoor): tickets there are
     * general admission and carry no seat.
     */
    public boolean hasReservableSeating() {
        return !theater.getReservables().isEmpty();
    }

    /**
     * Seats/spots still free for THIS showing. Booking state lives here, not on the
     * Reservable itself, because the theater's seat objects are shared by all its
     * showings.
     */
    public List<Reservable> getAvailableSeats() {
        List<Reservable> free = theater.getReservables();
        free.removeAll(bookedSeats);
        return free;
    }

    public boolean isBooked(Reservable seat) {
        return bookedSeats.contains(seat);
    }

    void markBooked(Reservable seat) {
        if (!theater.getReservables().contains(seat)) {
            throw new IllegalArgumentException(seat.getId() + " is not in " + theater.getName());
        }
        if (!bookedSeats.add(seat)) {
            throw new IllegalStateException(seat.getId() + " is already booked");
        }
    }
}
