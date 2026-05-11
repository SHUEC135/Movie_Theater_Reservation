package org.example.cli;

import org.example.service.*;
import org.example.token.EmailSender;

import java.util.Scanner;

public class CustomerApp {
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final TokenService tokenService;

    private final Scanner scanner;
    private final EmailSender emailSender;

    public CustomerApp(HallService hallService, MovieService movieService, ScreeningService screeningService,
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
        System.out.println("Customer functionalities are not implemented yet.");
        while (true) {
            System.out.println("=== Customer Menu ===");
            System.out.println("Please select a menu:");
            System.out.println("1. Make a reservation");
            System.out.println("2. Check the reservation(s)");
            System.out.println("3. Cancel the reservation");
            System.out.println("0. Logout");
            System.out.print(">");

            switch (scanner.nextLine().trim()) {
                case "1":
                    makeReservation();
                    break;
                case "2":
                    checkReservation();
                    break;
                case "3":
                    cancelReservation();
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

    public void makeReservation() {
        System.out.println("Making a reservation is not implemented yet.");
    }

    public void checkReservation() {
        System.out.println("Checking reservations is not implemented yet.");
    }

    public void cancelReservation() {
        System.out.println("Canceling a reservation is not implemented yet.");
    }
}
