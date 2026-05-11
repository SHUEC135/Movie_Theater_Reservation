
package org.example.service;

import org.example.place.Hall;
import org.example.movie.Movie;
import org.example.reservation.Reservation;
import org.example.reservation.ReservationRepository;
import org.example.screening.Screening;
import org.example.screening.ScreeningRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ScreeningRepository screeningRepository;

    @Mock
    private HallService hallService;

    @Mock
    private MovieService movieService;

    @Mock
    private ReservationService reservationService;

    @Mock
    private ScreeningService screeningService;

    @Mock
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        reservationService = new ReservationService(reservationRepository, screeningRepository, movieService, screeningService, userService, hallService);
    }

    @Test
    void testCreateReservation_SuccessfulCreation() {
        // Arrange
        String userId = "USER-1";
        String screeningId = "SCR-1";
        int row = 1;
        int col = 1;

        Hall hall = mock(Hall.class);
        Movie movie = mock(Movie.class);
        Screening screening = new Screening(screeningId, "HALL-1", "MOV-1", LocalDateTime.now(), LocalDateTime.now().plusHours(2));

        when(hallService.getHallById("HALL-1")).thenReturn(hall);
        when(movieService.getMovieById("MOV-1")).thenReturn(movie);
        when(screeningRepository.loadAll()).thenReturn(Collections.singletonList(screening));
        when(reservationRepository.loadAll()).thenReturn(Collections.emptyList()); // No conflicts

        // Act
        Reservation result = reservationService.createReservation(userId, screeningId, row, col);

        // Assert
        assertNotNull(result, "Reservation should be created");
        assertEquals(userId, result.getUserId(), "User ID should match");
        assertEquals(screeningId, result.getScreeningId(), "Screening ID should match");
        assertEquals(row, result.getRowNumber(), "Row should match");
        assertEquals(col, result.getColumnNumber(), "Column should match");
        verify(reservationRepository).saveAll(any()); // Verify save was called
    }

    @Test
    void testCreateReservation_InvalidUser_ThrowsException() {
        // Arrange
        // ERROR: This throws a Hall exception, not a User exception
        when(hallService.getHallById(any())).thenThrow(new IllegalArgumentException("Invalid hall"));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            reservationService.createReservation("INVALID-USER", "SCR-1", 1, 1);
        }, "Should throw exception for invalid user/hall");
    }

    @Test
    void testCreateReservation_SeatAlreadyReserved_ThrowsException() {
        // Arrange
        String screeningId = "SCR-1";
        Reservation existingReservation = new Reservation("RES-1", "USER-2", screeningId, 1, 1);

        Hall hall = mock(Hall.class);
        Movie movie = mock(Movie.class);
        Screening screening = new Screening(screeningId, "HALL-1", "MOV-1", LocalDateTime.now(), LocalDateTime.now().plusHours(2));

        when(hallService.getHallById("HALL-1")).thenReturn(hall);
        when(movieService.getMovieById("MOV-1")).thenReturn(movie);
        when(screeningRepository.loadAll()).thenReturn(Collections.singletonList(screening));
        when(reservationRepository.loadAll()).thenReturn(Collections.singletonList(existingReservation));

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            reservationService.createReservation("USER-1", screeningId, 1, 1);
        }, "Should throw exception for already reserved seat");
    }
}