package org.example.cli;

import org.example.service.*;
import org.example.token.EmailSender;

import java.util.Scanner;

public class AdminApp {
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final TokenService tokenService;

    private final Scanner scanner;
    private final EmailSender emailSender;

    public AdminApp(HallService hallService, MovieService movieService, ScreeningService screeningService,
                       UserService userService, ReservationService reservationService, TokenService tokenService, Scanner scanner, EmailSender emailSender) {
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.userService = userService;
        this.reservationService = reservationService;
        this.tokenService = tokenService;
        this.scanner = scanner;
        this.emailSender = emailSender;
    }


    public void start() {
        while (true) {
            System.out.println("=== Admin Menu ===");
            System.out.println("Please select a menu:");
            System.out.println("1. Resister a new hall");
            System.out.println("2. Resister a new movie");
            System.out.println("3. Resister a new screening");
            System.out.println("0. Logout");
            System.out.print(">");

            switch (scanner.nextLine().trim()) {
                case "1":
                    registerHall();
                    break;
                case "2":
                    registerMovie();
                    break;
                case "3":
                    registerScreening();
                    break;
                case "0":
                    System.out.println("Logging out...");
                    ConsoleApp app = new ConsoleApp(
                            hallService, movieService, screeningService,
                            userService, reservationService, tokenService, scanner, emailSender
                    );
                    app.start();
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
            }
        }
    }

    public void registerHall() {
        System.out.println("Registering a new hall...");
    }

    public void registerMovie() {
        System.out.println("Registering a new movie...");
    }

    public void registerScreening() {
        System.out.println("Registering a new screening...");
    }
}
