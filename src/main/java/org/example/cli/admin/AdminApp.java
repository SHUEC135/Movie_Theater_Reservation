package org.example.cli.admin;

import org.example.service.*;
import org.example.token.EmailSender;
import org.example.user.User;

import java.util.Scanner;

public class AdminApp {
    private final User user;
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final TokenService tokenService;

    private final Scanner scanner;
    private final EmailSender emailSender;

    public AdminApp(User user, HallService hallService, MovieService movieService, ScreeningService screeningService,
                       UserService userService, ReservationService reservationService, TokenService tokenService, Scanner scanner, EmailSender emailSender) {
        this.user = user;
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
            System.out.println("\n=== Admin Menu ===");
            System.out.println("Please select a menu:");
            System.out.println("1. Resister a new hall");
            System.out.println("2. Resister a new movie");
            System.out.println("3. Resister a new screening");
            System.out.println("4. Register a new admin or change an admin's password (Only for the super admin)");
            System.out.println("5. Browse the reservations");
            System.out.println("0. Logout");
            System.out.print(">");

            switch (scanner.nextLine().trim()) {
                case "1":
                    RegisterHall registerHall = new RegisterHall(hallService, scanner);
                    registerHall.start();
                    break;
                case "2":
                    RegisterMovie registerMovie = new RegisterMovie(movieService, scanner);
                    registerMovie.start();
                    break;
                case "3":
                    RegisterScreening registerScreening = new RegisterScreening(hallService, movieService, screeningService, scanner);
                    registerScreening.start();
                    break;
                case "4":
                    EditAdmin editAdmin = new EditAdmin(user, userService, tokenService, scanner, emailSender);
                    editAdmin.start();
                    break;
                case "5":
                    BrowseReservations browseReservations = new BrowseReservations(hallService, movieService, screeningService, reservationService, scanner);
                    browseReservations.start();
                    break;
                case "0":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
            }
        }
    }


    public void registerMovie() {
        System.out.println("Registering a new movie...");
    }

    public void registerScreening() {
        System.out.println("Registering a new screening...");
    }
}
