package org.example.cli;

import org.example.service.*;
import org.example.user.Role;
import org.example.user.User;

import java.util.Scanner;

public class ConsoleApp {
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final ReservationService reservationService;

    private final Scanner scanner;

    public ConsoleApp(HallService hallService, MovieService movieService, ScreeningService screeningService,
                      UserService userService, ReservationService reservationService, Scanner scanner) {
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.userService = userService;
        this.reservationService = reservationService;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\\n=== Movie Theater ===");
            System.out.println("Please select a menu:");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print(">");

            switch (scanner.nextLine().trim()) {
                case "1":
                    register();
                    break;
                case "2":
                    login();
                    break;

            }
        }
    }

    public void register() {
        System.out.println("Please enter your email.");
        System.out.print(">");
        String email = scanner.nextLine().trim();
        if (userService.isEmailExists(email)) {
            System.out.println("Email has already registered.");
            return;
        } else {
            System.out.println("Please enter your password.");
            System.out.print(">");
            String password = scanner.nextLine().trim();
            userService.createUser(email, password, Role.CUSTOMER);
        }
    }

    public void login() {
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        try {
            User user = userService.login(email, password);
            System.out.println("Logged in as " + user.getRole());
        } catch (IllegalArgumentException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }
}
