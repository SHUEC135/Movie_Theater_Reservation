package org.example.cli.customer;

import org.example.cli.admin.RegisterHall;
import org.example.movie.Movie;
import org.example.place.Seat;
import org.example.service.*;
import org.example.user.User;
import org.example.screening.Screening;
import org.example.place.Hall;
import org.example.reservation.Reservation;

import java.util.List;
import java.util.Scanner;

public class MakeReservation {
    private final User user;
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final Scanner scanner;

    public MakeReservation(User user, HallService hallService, MovieService movieService, ScreeningService screeningService, UserService userService, ReservationService reservationService, Scanner scanner) {
        this.user = user;
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.userService = userService;
        this.reservationService = reservationService;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\n=== Make a Reservation ===");
        Movie movie = selectMovie();
        if (movie == null) {
            return;
        }

        List<Screening> movieScreenings = screeningService.getScreeningsByMovie(movie);

        Screening selectedScreening = selectScreening(movieScreenings);
        if (selectedScreening == null) {
            return;
        }

        // Display the seat map for the selected screening
        displayHallSeatMap(selectedScreening);

        // Prompt for seat selection
        Hall hall = hallService.getHallById(selectedScreening.getHallId());
        List<Reservation> reservations = reservationService.getReservationsByScreening(selectedScreening.getScreeningId());

        while (true) {
            System.out.println("Enter the row number:");
            System.out.print(">");
            String rowInput = scanner.nextLine().trim();

            System.out.println("Enter the column number:");
            System.out.print(">");
            String colInput = scanner.nextLine().trim();

            try {
                int row = Integer.parseInt(rowInput);
                int col = Integer.parseInt(colInput);

                // Validate range
                if (row < 1 || row > hall.getRows() || col < 1 || col > hall.getColumns()) {
                    System.out.println("Error: Invalid seat position. Row must be 1-" + hall.getRows() + ", Column must be 1-" + hall.getColumns() + ".");
                    continue;
                }

                // Check if seat is already reserved
                boolean isReserved = reservations.stream()
                        .anyMatch(r -> r.getRowNumber() == row && r.getColumnNumber() == col);

                if (isReserved) {
                    System.out.println("Error: This seat is already reserved. Please choose another seat.");
                    continue;
                }

                // Create the reservation
                reservationService.createReservation(user.getUserId(), selectedScreening.getScreeningId(), row, col);
                System.out.println("Reservation successful! Seat " + row + "-" + col + " in " + hall.getName() + " for " + movie.getTitle() + ".");
                return;

            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter valid numbers for row and column.");
            } catch (Exception e) {
                System.out.println("Error creating reservation: " + e.getMessage());
            }
        }
    }



    private void displayAllMovies() {
        var movies = movieService.getAllMovies();  // Assumes this method exists in MovieService

        if (movies.isEmpty()) {
            System.out.println("No movies available.");
            return;
        }

        System.out.println("\n=== Registered Movies ===");
        System.out.printf("%-5s | %-30s | %-12s | %-20s | %-10s%n",
                "No.", "Title", "Movie ID", "Duration", "Rating");
        for (int i = 0; i < movies.size(); i++) {
            Movie movie = movies.get(i);
            long totalMinutes = movie.getLength().toMinutes();
            long hours = totalMinutes / 60;
            long minutes = totalMinutes % 60;

            String durationStr;
            if (hours == 0) {
                durationStr = minutes + " minutes";
            } else if (minutes == 0) {
                durationStr = hours + " hours";
            } else {
                durationStr = hours + " hours " + minutes + " minutes";
            }

            System.out.println("-".repeat(83));

            System.out.printf("%-5d | %-30s | %-12s | %-15s | %-10s%n",
                    i + 1,
                    movie.getTitle(),
                    movie.getMovieId(),
                    durationStr,
                    movie.getRating());
        }
        System.out.println();
    }

    private Movie selectMovie() {
        while (true) {
            displayAllMovies();
            System.out.println("Please select a movie by entering its number (or '0' to cancel).");
            System.out.print(">");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Selection cancelled.");
                return null;
            }

            try {
                int choice = Integer.parseInt(input);
                List<Movie> movies = movieService.getAllMovies();

                if (choice < 1 || choice > movies.size()) {
                    System.out.println("Error: Invalid selection. Please choose a number between 1 and " + movies.size() + ".");
                    continue;
                }

                Movie selectedMovie = movies.get(choice - 1);
                System.out.println("Selected movie: " + selectedMovie.getTitle() + " (ID: " + selectedMovie.getMovieId() + ")");
                return selectedMovie;

            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
    }

    private void displayUpcomingScreenings(List<Screening> screenings) {
        if (screenings.isEmpty()) {
            System.out.println("No screenings available.");
            return;
        }

        // Filter for screenings that have not played yet (start time is in the future)
        List<Screening> upcomingScreenings = screenings.stream()
                .filter(s -> s.getStartTime().isAfter(java.time.LocalDateTime.now()))
                .toList();

        if (upcomingScreenings.isEmpty()) {
            System.out.println("No upcoming screenings available.");
            return;
        }

        System.out.println("\n=== Upcoming Screenings ===");
        System.out.printf("%-5s | %-20s | %-15s | %-20s | %-20s | %-30s%n" ,
                "No.", "Screening ID", "Hall", "Start Time", "End Time","Movie Title");
        System.out.println("-".repeat(120));

        for (int i = 0; i < upcomingScreenings.size(); i++) {
            Screening screening = upcomingScreenings.get(i);
            String hallName = screeningService.getHallService().getHallById(screening.getHallId()).getName();
            String movieTitle = movieService.getMovieById(screening.getMovieId()).getTitle();

            System.out.printf("%-5d | %-20s | %-15s | %-20s | %-20s | %-30s%n",
                    i + 1,
                    screening.getScreeningId(),
                    hallName,
                    screening.getStartTime(),
                    screening.getEndTime(),
                    movieTitle
            );
        }
        System.out.println();
    }

    private Screening selectScreening(List<Screening> screenings) {
        while (true) {
            displayUpcomingScreenings(screenings);
            System.out.println("Please select a screening by entering its number (or '0' to cancel).");
            System.out.print(">");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Selection cancelled.");
                return null;
            }

            try {
                int choice = Integer.parseInt(input);

                // Filter for upcoming screenings
                List<Screening> upcomingScreenings = screenings.stream()
                        .filter(s -> s.getStartTime().isAfter(java.time.LocalDateTime.now()))
                        .toList();

                if (choice < 1 || choice > upcomingScreenings.size()) {
                    System.out.println("Error: Invalid selection. Please choose a number between 1 and " + upcomingScreenings.size() + ".");
                    continue;
                }

                Screening selectedScreening = upcomingScreenings.get(choice - 1);
                System.out.println("Selected screening: " + selectedScreening.getScreeningId() + " at " + selectedScreening.getStartTime());
                return selectedScreening;

            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
    }

    private void displayHallSeatMap(Screening screening) {
        try {
            Hall hall = hallService.getHallById(screening.getHallId());
            Movie movie = movieService.getMovieById(screening.getMovieId());

            System.out.println("\n=== Seat Map for " + movie.getTitle() + " ===");
            System.out.println("Hall: " + hall.getName());
            System.out.println("Start Time: " + screening.getStartTime());
            System.out.println("\nSeat Types:");
            System.out.println("  R = Regular Seat");
            System.out.println("  P = Premium Seat (+$5)");
            System.out.println("  W = Wheelchair Accessible");
            System.out.println("  x = Reserved");
            System.out.println();

            List<Reservation> reservations = reservationService.getReservationsByScreening(screening.getScreeningId());

            System.out.print("    "); // Spacing for row numbers
            for (int col = 1; col <= hall.getColumns(); col++) {
                System.out.printf("%2d ", col);
            }
            System.out.println();

            for (int row = 1; row <= hall.getRows(); row++) {
                System.out.printf("%2d: ", row);
                for (int col = 1; col <= hall.getColumns(); col++) {
                    Seat seat = hall.getSeat(row - 1, col - 1);  // Assuming 0-indexed

                    final int currentRow = row;
                    final int currentCol = col;
                    boolean isReserved = reservations.stream()
                            .anyMatch(r -> r.getRowNumber() == currentRow && r.getColumnNumber() == currentCol);

                    if (isReserved) {
                        System.out.print(" x ");
                    } else {
                        System.out.printf(" %s ", seat.getSeatType().getDisplayName());
                    }
                }
                System.out.println();
            }
            System.out.println();

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
