package org.example.service;

import org.example.movie.Movie;
import org.example.place.Hall;
import org.example.place.SeatType;
import org.example.reservation.Reservation;
import org.example.reservation.ReservationRepository;
import org.example.screening.ScreeningRepository;
import org.example.user.User;
import org.example.user.Role;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReservationService {
    private static final String RESERVATION_ID_PREFIX = "RSV-";

    private final ReservationRepository reservationRepository;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final HallService hallService;

    private final Map<String, Reservation> reservations;
    private int nextReservationNumber;

    public ReservationService(ReservationRepository reservationRepository,
                              ScreeningRepository screeningRepository,
                              MovieService movieService,
                              ScreeningService screeningService,
                              UserService userService,
                              HallService hallService) {
        this.reservationRepository = reservationRepository;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.userService = userService;
        this.hallService = hallService;

        this.reservations = new HashMap<String, Reservation>();
        for (Reservation r : reservationRepository.loadAll()) {
            reservations.put(r.getReservationId(), r);
        }

        this.nextReservationNumber = reservations.values().stream()
                .mapToInt(r -> extractNumberFromId(r.getReservationId()))
                .max().orElse(0) + 1;
    }

    public Reservation createReservation(String userId, String screeningId, int row, int column) {
        userService.getUserById(userId);
        screeningService.getScreeningById(screeningId);
        validateAgeRestriction(userService.getUserById(userId), movieService.getMovieById(screeningService.getScreeningById(screeningId).getMovieId()));
        System.out.println("Age verified. Proceeding with booking...");

        if (!isSeatUnavailable(screeningId, row, column)) {
            throw new IllegalStateException("That seat is not available");
        }
        String id = RESERVATION_ID_PREFIX + nextReservationNumber++;
        Reservation reservation = new Reservation(id, userId, screeningId, row, column);
        reservations.put(id, reservation);
        reservationRepository.saveAll(reservations.values());
        return reservation;
    }

    public boolean isSeatUnavailable(String screeningId, int row, int column) {
        String hallId = screeningService.getScreeningById(screeningId).getHallId();
        Hall hall = hallService.getHallById(hallId);
        if (hall.getSeatType(row, column) == SeatType.NON) {
            return false;  // seat doesn't exist (e.g., aisle gap)
        }
        boolean alreadyTaken = reservations.values().stream()
                .filter(r -> r.getScreeningId().equals(screeningId))
                .anyMatch(r -> r.row == row && r.column == column);
        return !alreadyTaken;
    }

    public Reservation getReservationById(String id) {
        Reservation reservation = reservations.get(id);
        if (reservation == null) {
            throw new IllegalArgumentException("No reservation found with id: " + id);
        }
        return reservation;
    }

    public void cancelReservation(String reservationId) {
        Reservation reservation = reservations.get(reservationId);
        if (reservation == null) {
            throw new IllegalArgumentException("No reservation found with id: " + reservationId);
        }
        reservations.remove(reservationId);
        reservationRepository.saveAll(reservations.values());
    }

    public List<Reservation> getUserReservations(String userId) {
        return reservationRepository.loadAll().stream()
                .filter(res -> res.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public void validateAgeRestriction(User user, Movie movie) {
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.SUPER_ADMIN) {
            return;
        }

        int userAge = user.getCurrentAge();
        int minimumAge = movie.getRating().getMinimumAge();
        if (userAge < minimumAge) {
            throw new IllegalArgumentException("User does not meet the age requirement for this movie.");
        }
    }

    public List<Reservation> getReservationsByScreening(String screeningId) {
        return reservationRepository.loadAll().stream()
                .filter(r -> r.getScreeningId().equals(screeningId))
                .toList();
    }

    public List<Reservation> getReservationsByUser(String userId) {
        return reservationRepository.loadAll().stream()
                .filter(r -> r.getUserId().equals(userId))
                .toList();
    }

    private static int extractNumberFromId(String id) {
        return Integer.parseInt(id.substring(RESERVATION_ID_PREFIX.length()));
    }
}
