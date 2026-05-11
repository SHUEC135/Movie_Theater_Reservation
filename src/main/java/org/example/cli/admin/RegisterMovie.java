package org.example.cli.admin;

import org.example.movie.Rating;
import org.example.service.MovieService;

import java.time.Duration;
import java.util.Scanner;

public class RegisterMovie {
    private final MovieService movieService;
    private final Scanner scanner;

    public RegisterMovie(MovieService movieService, Scanner scanner) {
        this.movieService = movieService;
        this.scanner = scanner;
    }

    public void start() {
        String title;
        Duration duration;
        Rating rating;

        while (true) {
            System.out.println("Please enter the title of the new movie (or '0' to cancel).");
            System.out.print(">");
            title = scanner.nextLine().trim();
            if (title.equals("0")) {
                System.out.println("Registration cancelled.");
                return;
            }
            if (title.isEmpty()) {
                System.out.println("Error: Movie title cannot be empty. Please try again.");
            } else {
                break;
            }
        }
        while (true) {
            System.out.println("Please enter the duration of the movie in minutes.");
            System.out.print(">");
            String durationString = scanner.nextLine().trim();
            try {
                int durationMinutes = Integer.parseInt(durationString);
                if (durationMinutes <= 0) {
                    System.out.println("Error: Duration must be a positive integer. Please try again.");
                    continue;
                }
                duration = Duration.ofMinutes(durationMinutes);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number for the duration. Please try again.");
            }
        }
        while (true) {
            System.out.println("Please select the rating of the movie.");
            System.out.println("1. 1S");
            System.out.println("2. 7");
            System.out.println("3. 12");
            System.out.println("4. 16");
            System.out.println("5. 18");
            System.out.print(">");
            String ratingString = scanner.nextLine().trim();
            switch (ratingString) {
                case "1":
                    rating = Rating.S;
                    break;
                case "2":
                    rating = Rating.AGE_7;
                    break;
                case "3":
                    rating = Rating.AGE_12;
                    break;
                case "4":
                    rating = Rating.AGE_16;
                    break;
                case "5":
                    rating = Rating.AGE_18;
                    break;
                default:
                    System.out.println("Error: Invalid option for rating. Please try again.");
                    continue;
            }
            break;
        }

        movieService.createMovie(title, duration, rating);
        System.out.println("Movie registered successfully.");
    }
}
