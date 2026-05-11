package org.example.screening;

import org.example.movie.Movie;

import java.time.LocalDateTime;

public class Screening {
    private final String screeningId;
    private final String hallId;
    private final String movieId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;

    public Screening(String screeningId, String hallId, String movieId, LocalDateTime startTime, LocalDateTime endTime) {
        this.screeningId = screeningId;
        this.hallId = hallId;
        this.movieId = movieId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getScreeningId() {
        return screeningId;
    }

    public String getHallId() {
        return hallId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getMovieId() {
        return movieId;
    }

    public LocalDateTime computeEndTime(Movie movie) {
        return startTime.plus(movie.getDuration());
    }
}
