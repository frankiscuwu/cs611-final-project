package BookingSystem;

import TheaterSystem.Reserveable;
import TheaterSystem.Theater;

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
    private final Set<Reserveable> bookedSeats = new HashSet<>();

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

    public List<Reserveable> getAvailableSeats() {
        List<Reserveable> free = new ArrayList<>(theater.getSeats());
        free.removeAll(bookedSeats);
        return free;
    }

    public boolean isBooked(Reserveable seat) {
        return bookedSeats.contains(seat);
    }

    void markBooked(Reserveable seat) {
        if (!theater.getSeats().contains(seat)) {
            throw new IllegalArgumentException("Seat " + seat.getId() + " is not in " + theater.getName());
        }
        if (!bookedSeats.add(seat)) {
            throw new IllegalStateException("Seat " + seat.getId() + " is already booked");
        }
    }
}
