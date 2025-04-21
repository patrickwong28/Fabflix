package Models;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class Movie {
    private final String id;
    private final String title;
    private final String year;
    private final String director;
    private final String rating;

    private List<Star> stars = new ArrayList<>();
    private List<String> genres = new ArrayList<>();

    private Movie(MovieBuilder builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.year = builder.year;
        this.director = builder.director;
        this.rating = builder.rating;
    }

    public static class MovieBuilder {
        private String id;
        private String title;
        private String year;
        private String director;
        private String rating;

        public MovieBuilder setId(String id) {
            this.id = id;
            return this;
        }

        public MovieBuilder setTitle(String title) {
            this.title = title;
            return this;
        }

        public MovieBuilder setYear(String year) {
            this.year = year;
            return this;
        }

        public MovieBuilder setDirector(String director) {
            this.director = director;
            return this;
        }

        public MovieBuilder setRating(String rating) {
            this.rating = rating;
            return this;
        }

        public Movie build() {
            return new Movie(this);
        }
    }

    public void addStar(Star star) {
        this.stars.add(star);
    }

    public void addGenre(String genre) {
        this.genres.add(genre);
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getYear() { return year; }
    public String getDirector() { return director; }
    public String getRating() { return rating; }
    public List<Star> getStars() { return stars; }
    public List<String> getGenres() { return genres; }

    public JsonObject toJsonObject() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("movieId", id);
        jsonObject.addProperty("movieTitle", title);
        jsonObject.addProperty("movieYear", year);
        jsonObject.addProperty("movieDirector", director);
        jsonObject.addProperty("movieRating", rating);

        JsonArray genresArray = new JsonArray();
        for (String genre : genres) {
            genresArray.add(genre);
        }
        jsonObject.add("movieGenres", genresArray);

        JsonArray starsArray = new JsonArray();
        for (Star star : stars) {
            starsArray.add(star.toJsonObject());
        }
        jsonObject.add("movieStars", starsArray);

        return jsonObject;
    }
}
