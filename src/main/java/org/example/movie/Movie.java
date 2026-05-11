package org.example.movie;


import java.time.Duration;

public class Movie {
    private String movieId;
    private String title;
    private Duration duration;
    private Rating rating;

    public Movie(String movieId, String title, Duration duration, Rating rating) {
        this.movieId = movieId;
        this.title = title;
        this.duration = duration;
        this.rating = rating;
    }

    public String getMovieId() {
        return movieId;
    }

    public Duration getDuration() {
        return duration;
    }

    public Rating getRating() { return rating; }

    public String getTitle() {
        return title;
    }

    public Duration getLength() {
        return duration;
    }

}
