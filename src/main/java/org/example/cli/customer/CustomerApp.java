package org.example.cli.customer;

import org.example.cli.ConsoleApp;
import org.example.service.*;
import org.example.token.EmailSender;
import org.example.user.User;

import java.util.Scanner;

public class CustomerApp {
    private final User user;
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final ReservationService reservationService;


    private final Scanner scanner;

    public CustomerApp(User user, HallService hallService, MovieService movieService, ScreeningService screeningService,
                       UserService userService, ReservationService reservationService, Scanner scanner) {
        this.user = user;
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.userService = userService;
        this.reservationService = reservationService;

        this.scanner = scanner;
    }

    public void start() {
//        System.out.println("Customer functionalities are not implemented yet.");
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
                    MakeReservation makeReservation = new MakeReservation(user, hallService, movieService, screeningService, userService, reservationService, scanner);
                    makeReservation.start();
                    break;
                case "2":
                    CheckReservation checkReservation = new CheckReservation(user, reservationService,hallService, movieService, screeningService,  scanner);
                    checkReservation.start();
                    break;
                case "3":
                    CancelReservation cancelReservation = new CancelReservation(user, reservationService,hallService, movieService, screeningService,  scanner);
                    cancelReservation.start();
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

//    public void makeReservation() {
//        System.out.println("Making a reservation is not implemented yet.");
//    }
//
//    public void checkReservation() {
//        System.out.println("Checking reservations is not implemented yet.");
//    }
//
//    public void cancelReservation() {
//        System.out.println("Canceling a reservation is not implemented yet.");
//    }
}
