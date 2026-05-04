package org.example.movie;


import java.time.Duration;

public class Movie {
    private String movieId;
    private String title;
    private Duration duration;

    public Movie(String movieId, String title, Duration duration) {
        this.movieId = movieId;
        this.title = title;
        this.duration = duration;
    }

    public String getMovieId() {
        return movieId;
    }

    public Duration getDuration() {
        return duration;
    }

}
