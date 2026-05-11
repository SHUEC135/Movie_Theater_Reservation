package org.example.service;

import org.example.place.Hall;
import org.example.place.SeatType;
import org.example.reservation.Reservation;
import org.example.reservation.ReservationRepository;

import java.util.HashMap;
import java.util.Map;

public class ReservationService {
    private static final String RESERVATION_ID_PREFIX = "RSV-";

    private final ReservationRepository reservationRepository;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final HallService hallService;

    private final Map<String, Reservation> reservations;
    private int nextReservationNumber;

    public ReservationService(ReservationRepository reservationRepository,
                              ScreeningService screeningService,
                              UserService userService,
                              HallService hallService) {
        this.reservationRepository = reservationRepository;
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

    private static int extractNumberFromId(String id) {
        return Integer.parseInt(id.substring(RESERVATION_ID_PREFIX.length()));
    }
}
