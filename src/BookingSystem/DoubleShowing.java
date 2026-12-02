import java.util.Date;

public class DoubleShowing extends Showing{
    private Movie[] movies;

    public DoubleShowing(int id, Movie[] movies, Date startTime, Theater theater) {
        this.id = id;
        this.movies = movies;
        this.startTime = startTime;
        this.theater = theater;
    }

    public Movie[] getMovies() {
        return movies;
    }
}
