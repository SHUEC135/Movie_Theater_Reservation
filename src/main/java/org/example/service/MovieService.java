package org.example.service;

import org.example.movie.MovieRepository;
import org.example.movie.Movie;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class MovieService {
    private static final String MOVIE_ID_PREFIX = "MOV-";

    private final MovieRepository movieRepository;
    private final Map<String, Movie> movies;
    private int nextMovieNumber;

    public MovieService(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
        this.movies = new HashMap<String, Movie>();
        for (Movie m : movieRepository.loadAll()) {
            movies.put(m.getMovieId(), m);
        }
        this.nextMovieNumber = movies.values().stream()
                .mapToInt(m -> extractNumberFromId(m.getMovieId()))
                .max().orElse(0) + 1;

    }

    public Movie createMovie(String title, Duration length) {
        String id = MOVIE_ID_PREFIX + nextMovieNumber++;
        Movie movie = new Movie(id, title, length);
        movies.put(id, movie);
        movieRepository.saveAll(movies.values());
        return movie;
    }

    public Movie getMovieById(String id) {
        Movie movie = movies.get(id);
        if (movie == null) {
            throw new IllegalArgumentException("No movie found with id: " + id);
        }
        return movie;
    }

    private static int extractNumberFromId(String id) {
        return Integer.parseInt(id.substring(MOVIE_ID_PREFIX.length()));
    }
}
