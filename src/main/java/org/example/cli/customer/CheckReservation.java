package org.example.cli.customer;

import org.example.place.Hall;
import org.example.movie.Movie;
import org.example.reservation.Reservation;
import org.example.screening.Screening;
import org.example.service.*;
import org.example.user.User;

import java.util.List;
import java.util.Scanner;

public class CheckReservation {
    private final User user;
    private final ReservationService reservationService;
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final Scanner scanner;

    public CheckReservation(User user, ReservationService reservationService, HallService hallService,
                            MovieService movieService, ScreeningService screeningService, Scanner scanner) {
        this.user = user;
        this.reservationService = reservationService;
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\n=== Your Reservations ===");

        List<Reservation> reservations = reservationService.getReservationsByUser(user.getUserId());

        if (reservations.isEmpty()) {
            System.out.println("You have no reservations.");
            return;
        }

        System.out.printf("%-5s | %-30s | %-15s | %-20s | %-10s%n",
                "No.", "Movie Title", "Hall", "Screening Time", "Seat");
        System.out.println("-".repeat(95));

        for (int i = 0; i < reservations.size(); i++) {
            Reservation reservation = reservations.get(i);

            try {
                Screening screening = screeningService.getScreeningById(reservation.getScreeningId());
                Movie movie = movieService.getMovieById(screening.getMovieId());
                Hall hall = hallService.getHallById(screening.getHallId());

                String seat = reservation.getRowNumber() + "-" + reservation.getColumnNumber();

                System.out.printf("%-5d | %-30s | %-15s | %-20s | %-10s%n",
                        i + 1,
                        movie.getTitle(),
                        hall.getName(),
                        screening.getStartTime(),
                        seat);
            } catch (IllegalArgumentException e) {
                System.out.printf("%-5d | Error loading reservation details: %s%n", i + 1, e.getMessage());
            }
        }
        System.out.println();

        // Optional: Add a prompt to return to menu
        System.out.println("Press Enter to return to the menu.");
        scanner.nextLine();
    }
}