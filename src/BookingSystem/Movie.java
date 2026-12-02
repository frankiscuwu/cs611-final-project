import java.util.Date;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private Date releaseDate;

    public Movie(int id, String title, String genre, Date releaseDate) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.releaseDate = releaseDate;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public Date getReleaseDate() {
        return releaseDate;
    }
}
