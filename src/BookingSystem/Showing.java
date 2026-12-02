import java.util.Date;

public class Showing {
    protected int id;
    private Movie movie;
    protected Date startTime;
    protected Theater theater;
    protected Reserveable[] seats;

    public Showing(int id, Movie movie, Date startTime, Theater theater) {
        this.id = id;
        this.movie = movie;
        this.startTime = startTime;
        this.theater = theater;
    }

    public Movie getMovie() {
        return movie;
    }

    public Theater getTheater() {
        return theater;
    }

    public Date getStartTime() {
        return startTime;
    }

    public Reserveable[] getSeats() {
        return seats;
    }
}
