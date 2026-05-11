package org.example.service;

import org.example.place.Hall;
import org.example.movie.Movie;
import org.example.screening.Screening;
import org.example.screening.ScreeningRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScreeningService {
    private static final String SCREENING_ID_PREFIX = "SCR-";

    private final ScreeningRepository screeningRepository;
    private final HallService hallService;       // ← needed for validation
    private final MovieService movieService;     // ← needed for validation

    private final Map<String, Screening> screenings;
    private int nextScreeningNumber;

    public ScreeningService(ScreeningRepository screeningRepository,
                            HallService hallService,
                            MovieService movieService) {
        this.screeningRepository = screeningRepository;
        this.hallService = hallService;
        this.movieService = movieService;

        this.screenings = new HashMap<String, Screening>();
        for (Screening s : screeningRepository.loadAll()) {
            screenings.put(s.getScreeningId(), s);
        }
        this.nextScreeningNumber = screenings.values().stream()
                .mapToInt(s -> extractNumberFromId(s.getScreeningId()))
                .max().orElse(0) + 1;
    }

    public Screening createScreening(String hallId, String movieId,
                                     LocalDateTime startTime) {
        // Validate that the hall and movie exist
        Hall hall = hallService.getHallById(hallId);          // throws if missing
        Movie movie = movieService.getMovieById(movieId);     // throws if missing

        // Validate no time conflict in this hall
        boolean conflict = screenings.values().stream()
                .filter(s -> s.getHallId().equals(hallId))
                .anyMatch(s -> overlaps(s, startTime, movie.getDuration()));
        if (conflict) {
            String hallName = hallService.getHallById(hallId).getName();
            throw new IllegalStateException("Time conflict in hall: " + hallName);
        }

        String id = SCREENING_ID_PREFIX + nextScreeningNumber++;
        LocalDateTime endTime = computeEndTime(startTime, movie.getDuration());
        Screening screening = new Screening(id, hallId, movieId, startTime, endTime);
        screenings.put(id, screening);
        screeningRepository.saveAll(screenings.values());
        return screening;
    }

    public Screening getScreeningById(String id) {
        Screening screening = screenings.get(id);
        if (screening == null) {
            throw new IllegalArgumentException("No screening found with id: " + id);
        }
        return screening;
    }

    private static int extractNumberFromId(String id) {
        return Integer.parseInt(id.substring(SCREENING_ID_PREFIX.length()));
    }

    public boolean overlaps(Screening screening, LocalDateTime startTime, Duration duration) {
        LocalDateTime endTime = startTime.plus(duration);
        return startTime.isBefore(screening.getEndTime()) && endTime.isAfter(screening.getStartTime());
    }

    public List<Screening> getScreeningsByMovie(Movie movie) {
        if (movie == null) {
            throw new IllegalArgumentException("Movie cannot be null");
        }
        return screenings.values().stream()
                .filter(s -> s.getMovieId().equals(movie.getMovieId()))
                .toList();
    }

    public HallService getHallService() {
        return hallService;
    }

    public LocalDateTime computeEndTime(LocalDateTime startTime, Duration duration) {
        return startTime.plus(duration);
    }
}