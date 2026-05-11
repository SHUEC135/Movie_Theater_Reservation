package org.example.cli.customer;

import org.example.place.Hall;
import org.example.movie.Movie;
import org.example.reservation.Reservation;
import org.example.screening.Screening;
import org.example.service.*;
import org.example.user.User;

import java.util.List;
import java.util.Scanner;

public class CancelReservation {
    private final User user;
    private final ReservationService reservationService;
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final Scanner scanner;

    public CancelReservation(User user, ReservationService reservationService, HallService hallService,
                             MovieService movieService, ScreeningService screeningService, Scanner scanner) {
        this.user = user;
        this.reservationService = reservationService;
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\n=== Cancel a Reservation ===");

        List<Reservation> reservations = reservationService.getReservationsByUser(user.getUserId());

        if (reservations.isEmpty()) {
            System.out.println("You have no reservations to cancel.");
            return;
        }

        // Display reservations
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

        // Select reservation to cancel
        while (true) {
            System.out.println("Enter the number of the reservation to cancel (or '0' to go back):");
            System.out.print(">");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Returning to menu.");
                return;
            }

            try {
                int choice = Integer.parseInt(input);

                if (choice < 1 || choice > reservations.size()) {
                    System.out.println("Error: Invalid selection. Please choose a number between 1 and " + reservations.size() + ".");
                    continue;
                }

                Reservation selectedReservation = reservations.get(choice - 1);

                // Confirmation
                System.out.println("Are you sure you want to cancel this reservation? (y/n)");
                System.out.print(">");
                String confirm = scanner.nextLine().trim().toLowerCase();

                if (confirm.equals("y") || confirm.equals("yes")) {
                    reservationService.cancelReservation(selectedReservation.getReservationId());
                    System.out.println("Reservation cancelled successfully.");
                    return;
                } else {
                    System.out.println("Cancellation aborted.");
                    continue;
                }

            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            } catch (Exception e) {
                System.out.println("Error cancelling reservation: " + e.getMessage());
            }
        }
    }
}