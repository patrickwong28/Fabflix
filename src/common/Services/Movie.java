package common.Services;
import java.util.ArrayList;
import java.util.Objects;

public class Movie {
    private String id;
    private String title;
    private int year;
    private String director;

    ArrayList<String> genres = new ArrayList<>();

    public Movie (String id, String title, int year, String director) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.director = director;
    }

    public Movie (String id, String title, String director) {
        this.id = id;
        this.title = title;
        this.year = -1;
        this.director = director;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public String getDirector() {
        return director;
    }

    public ArrayList<String> getGenres() {
        return genres;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public void addGenre(String genre) {
        genres.add(genre);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Movie movie = (Movie) object;
        return year == movie.getYear() && Objects.equals(id, movie.getId()) && Objects.equals(title, movie.getTitle()) && Objects.equals(director, movie.getDirector());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, year, director);
    }
}
