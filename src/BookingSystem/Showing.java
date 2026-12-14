package BookingSystem;

import TheaterSystem.seating.Reservable;
import TheaterSystem.theater.Theater;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** A movie at a theater at a set time; tracks which seats are booked. */
public class Showing {
    protected final int id;
    protected final List<Movie> movies;
    protected final LocalDateTime startTime;
    protected final Theater theater;
    private final Set<Reservable> bookedSeats = new HashSet<>();
    private int generalAdmissionSold = 0;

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

    public LocalDateTime getEndTime() {
        return startTime.plusMinutes(movies.stream().mapToInt(Movie::getRuntimeMinutes).sum());
    }

    /** True once the showing has begun; it can no longer be booked or cancelled. */
    public boolean hasStarted(LocalDateTime now) {
        return !now.isBefore(startTime);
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

    /** Tickets still available for this showing, assigned or general admission. */
    public int getRemainingCapacity() {
        return theater.getCapacity() - bookedSeats.size() - generalAdmissionSold;
    }

    public boolean isSoldOut() {
        return getRemainingCapacity() <= 0;
    }

    /** Counts one general-admission ticket; throws if the showing is full. */
    void markGeneralAdmission() {
        if (hasReservableSeating()) {
            throw new IllegalArgumentException(theater.getName() + " has assigned seating; choose a seat");
        }
        if (isSoldOut()) {
            throw new IllegalStateException("Showing " + id + " is sold out");
        }
        generalAdmissionSold++;
    }

    void markBooked(Reservable seat) {
        if (!theater.getReservables().contains(seat)) {
            throw new IllegalArgumentException(seat.getId() + " is not in " + theater.getName());
        }
        if (!bookedSeats.add(seat)) {
            throw new IllegalStateException(seat.getId() + " is already booked");
        }
    }

    /** Undoes markBooked (ticket cancelled or failed to save). */
    void unmarkBooked(Reservable seat) {
        bookedSeats.remove(seat);
    }

    /** Undoes markGeneralAdmission. */
    void unmarkGeneralAdmission() {
        if (generalAdmissionSold > 0) {
            generalAdmissionSold--;
        }
    }

    @Override
    public String toString() {
        return movies.stream().map(Movie::getTitle).collect(Collectors.joining(" + ")) + " at " + theater.getName() + ", " + startTime.format(DataLoader.SHOWTIME);
    }
}
