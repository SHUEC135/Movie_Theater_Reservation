package org.example.cli.admin;

import org.example.movie.Movie;
import org.example.screening.Screening;
import org.example.service.*;
import org.example.place.Hall;
import org.example.place.Seat;
import org.example.reservation.Reservation;

import java.util.List;
import java.util.Scanner;

public class BrowseReservation {
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final ReservationService reservationService;
    private final Scanner scanner;

    public BrowseReservation(HallService hallService, MovieService movieService, ScreeningService screeningService,
                             ReservationService reservationService, Scanner scanner) {
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.reservationService = reservationService;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\n=== Browse Reservations ===");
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

        // Optional: Prompt to browse another or return
        System.out.println("Press Enter to return to the admin menu.");
        scanner.nextLine();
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

    private Screening selectScreening(List<Screening> screenings) {
        while (true) {
            displayAllScreenings(screenings);
            System.out.println("Please select a screening by entering its number (or '0' to cancel).");
            System.out.print(">");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Selection cancelled.");
                return null;
            }

            try {
                int choice = Integer.parseInt(input);
                List<Screening> allScreenings = screenings;  // No filtering for admin

                if (choice < 1 || choice > allScreenings.size()) {
                    System.out.println("Error: Invalid selection. Please choose a number between 1 and " + allScreenings.size() + ".");
                    continue;
                }

                Screening selectedScreening = allScreenings.get(choice - 1);
                System.out.println("Selected screening: " + selectedScreening.getScreeningId() + " at " + selectedScreening.getStartTime());
                return selectedScreening;

            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
    }

    private void displayAllMovies() {
        var movies = movieService.getAllMovies();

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

    private void displayAllScreenings(List<Screening> screenings) {
        if (screenings.isEmpty()) {
            System.out.println("No screenings available.");
            return;
        }

        System.out.println("\n=== All Screenings for Selected Movie ===");
        System.out.printf("%-5s | %-20s | %-15s | %-20s | %-20s | %-30s%n" ,
                "No.", "Screening ID", "Hall", "Start Time", "End Time","Movie Title");
        System.out.println("-".repeat(120));

        for (int i = 0; i < screenings.size(); i++) {
            Screening screening = screenings.get(i);
            String hallName = hallService.getHallById(screening.getHallId()).getName();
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

    private void displayHallSeatMap(Screening screening) {
        try {
            Hall hall = hallService.getHallById(screening.getHallId());
            Movie movie = movieService.getMovieById(screening.getMovieId());

            System.out.println("\n=== Seat Map for " + movie.getTitle() + " ===");
            System.out.println("Hall: " + hall.getName());
            System.out.println("Start Time: " + screening.getStartTime());
            System.out.println("\nLegend:");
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
                    Seat seat = hall.getSeat(row - 1, col - 1);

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