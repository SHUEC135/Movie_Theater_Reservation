package org.example.cli.admin;

import org.example.movie.Movie;
import org.example.place.Hall;
import org.example.service.HallService;
import org.example.service.MovieService;
import org.example.service.ScreeningService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class RegisterScreening {
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final Scanner scanner;

    public RegisterScreening(HallService hallService, MovieService movieService, ScreeningService screeningService, Scanner scanner) {
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("\n=== Register a New Screening ===");
        Hall hall = selectHall();
        if (hall == null) {
            return;
        }
        Movie movie = selectMovie();
        if (movie == null) {
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime screeningTime = null;

        while (screeningTime == null) {
            System.out.println("Enter the screening time (format: YYYY-MM-DD HH:MM, e.g., 2024-12-31 19:30):");
            System.out.print(">");
            String input = scanner.nextLine().trim();

            try {
                screeningTime = LocalDateTime.parse(input, formatter);
                System.out.println("Screening time set to: " + screeningTime);
            } catch (DateTimeParseException e) {
                System.out.println("Error: Invalid format. Please use YYYY-MM-DD HH:MM (e.g., 2024-12-31 19:30).");
            }
        }

        // Create the screening (assumes ScreeningService has createScreening method)
        try {
            screeningService.createScreening(hall.getHallId(), movie.getMovieId(), screeningTime);
            System.out.println("Screening registered successfully!");
        } catch (Exception e) {
            System.out.println("Error registering screening: " + e.getMessage());
        }
    }

    private void displayAllHalls() {
        List<Hall> halls = hallService.getAllHalls();

        if (halls.isEmpty()) {
            System.out.println("No halls available.");
            return;
        }

        System.out.println("\n=== Registered Halls ===");
        System.out.printf("%-5s | %-25s | %-12s | %-6s | %-9s | %-12s%n",
                "No.", "Hall Name", "Hall ID", "Rows", "Columns", "Total Seats");
        for (int i = 0; i < halls.size(); i++) {
            var hall = halls.get(i);
            System.out.println("-".repeat(82));
            System.out.printf("%-5d | %-25s | %-12s | %-6d | %-9d | %-12d%n",
                    i + 1,
                    hall.getName(),
                    hall.getHallId(),
                    hall.getRows(),
                    hall.getColumns(),
                    hall.getRows() * hall.getColumns());
        }
        System.out.println();
    }

    private Hall selectHall() {
        while (true) {
            displayAllHalls();
            System.out.println("Please select a hall by entering its number (or '0' to cancel).");
            System.out.print(">");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                System.out.println("Selection cancelled.");
                return null;
            }

            try {
                int choice = Integer.parseInt(input);
                List<Hall> halls = hallService.getAllHalls();

                if (choice < 1 || choice > halls.size()) {
                    System.out.println("Error: Invalid selection. Please choose a number between 1 and " + halls.size() + ".");
                    continue;
                }

                Hall selectedHall = halls.get(choice - 1);
                System.out.println("Selected hall: " + selectedHall.getName() + " (ID: " + selectedHall.getHallId() + ")\n");
                return selectedHall;

            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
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
        System.out.printf("%-5s | %-30s | %-12s | %-15s | %-10s%n",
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
            System.out.printf("%-5d | %-30s | %-12s | %-20s | %-10s%n",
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
}
