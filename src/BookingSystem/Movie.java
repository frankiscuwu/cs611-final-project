package BookingSystem;

import java.time.LocalDate;

/** A movie: title, genre, runtime and release date. */
public class Movie {
    private final int id;
    private final String title;
    private final String genre;
    private final LocalDate releaseDate;
    private final int runtimeMinutes;

    public Movie(int id, String title, String genre, int runtimeMinutes, LocalDate releaseDate) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.releaseDate = releaseDate;
        this.runtimeMinutes = runtimeMinutes;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public int getRuntimeMinutes() {
        return runtimeMinutes;
    }

    @Override
    public String toString() {
        return title;
    }
}
