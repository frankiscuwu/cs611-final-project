package BookingSystem;

import TheaterSystem.theater.Theater;

import java.time.LocalDateTime;
import java.util.Arrays;

public class DoubleShowing extends Showing {
    public DoubleShowing(int id, Movie first, Movie second, LocalDateTime startTime, Theater theater) {
        super(id, Arrays.asList(first, second), startTime, theater);
    }
}
