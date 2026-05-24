package org.example.cli;

import org.example.cli.admin.AdminApp;
import org.example.cli.customer.CustomerApp;
import org.example.service.*;
import org.example.token.EmailSender;
import org.example.token.Token;
import org.example.user.Role;
import org.example.user.User;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleApp {
    private final HallService hallService;
    private final MovieService movieService;
    private final ScreeningService screeningService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final TokenService tokenService;

    private final Scanner scanner;
    private final EmailSender emailSender;

    public ConsoleApp(HallService hallService, MovieService movieService, ScreeningService screeningService,
                      UserService userService, ReservationService reservationService, TokenService tokenService, Scanner scanner, EmailSender emailSender) {
        this.hallService = hallService;
        this.movieService = movieService;
        this.screeningService = screeningService;
        this.userService = userService;
        this.reservationService = reservationService;
        this.tokenService = tokenService;

        this.emailSender = emailSender;
        this.scanner = scanner;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== Movie Theater ===");
            System.out.println("Please select a menu:");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Reset Password");
            System.out.println("0. Exit");
            System.out.print(">");

            switch (scanner.nextLine().trim()) {
                case "1":
                    register();
                    break;
                case "2":
                    login();
                    break;
                case "3":
                    resetPassword();
                    break;
                case "0":
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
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
        }
        System.out.println("Please enter your password.");
        System.out.print(">");
        String password = scanner.nextLine().trim();
        System.out.println("Please enter your date of birth (YYYY-MM-DD):");
        LocalDate dateOfBirth = null;

        while (dateOfBirth == null) {
            System.out.print(">");
            String dobInput = scanner.nextLine().trim();

            try {
                // Parse the string into a LocalDate object
                dateOfBirth = LocalDate.parse(dobInput);

                // Logical validation: Make sure they aren't born in the future
                if (dateOfBirth.isAfter(LocalDate.now())) {
                    System.out.println("Date of birth cannot be in the future. Please try again.");
                    dateOfBirth = null; // Reset to null to force the loop to repeat
                }
            } catch (DateTimeParseException e) {
                // If the user types "Jan 5th" or "2002/02/10", it throws this exception
                System.out.println("Invalid format. Please use YYYY-MM-DD (e.g., 2002-02-10).");
            }
        }
        try {
            userService.createCustomer(email, password, Role.CUSTOMER, dateOfBirth);
            System.out.println("Registration successful. You can now log in.");
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
            return;
        }
    }

    public void login() {
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        try {
            User user = userService.login(email, password);
            // Check if the user (a new admin) must change their password (e.g., first login with a temporary password)
            if (user.getMustChangePassword()) {
                System.out.println("\n*** SECURITY ALERT ***");
                System.out.println("You are using a temporary password. You must set a new password to continue.");
                System.out.print("Enter your new private password: > ");
                String newPassword = scanner.nextLine().trim();

                userService.changePassword(user.getUserId(), newPassword);
                System.out.println("Password updated successfully! Welcome to the system.");
            }
            // ------------------------
            System.out.println("Logged in as " + user.getRole());
            if (user.getRole().equals(Role.ADMIN) || user.getRole().equals(Role.SUPER_ADMIN)) {
                AdminApp adminApp = new AdminApp(
                        user, hallService, movieService, screeningService,
                        userService, reservationService, tokenService, scanner, emailSender
                );
                adminApp.start();
            } else {
                CustomerApp customerApp = new CustomerApp(
                        user, hallService, movieService, screeningService,
                        userService, reservationService, scanner
                );
                customerApp.start();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    public void resetPassword() {
        System.out.println("Please enter your email.");
        String email = scanner.nextLine().trim();
        if (!userService.isEmailExists(email)) {
            System.out.println("No account found with that email.");
            return;
        }
        if (userService.getUserByEmail(email).getRole() == Role.ADMIN) {
            System.out.println("Admin password reset is not allowed through this interface.");
            return;
        }

        Token token = tokenService.createToken(email, java.time.LocalDateTime.now().plusMinutes(10));
        try {
            emailSender.sendEmail(email, token.getToken());
        } catch (RuntimeException e) {
            System.out.println("Failed to send password reset email: " + e.getMessage());
            return;
        }
        int attempts = 6;
        while (attempts > 0) {
            System.out.println("Password reset token has been sent to your email address. Please enter the code.");
            System.out.print(">");
            String inputToken = scanner.nextLine().trim();

            if (tokenService.isValid(email, inputToken)) {
                System.out.println("Token validated successfully.");
                break;
            } else {
                attempts--;
                System.out.println("Invalid or expired token. Attempts remaining: " + attempts);
                if (attempts == 0) {
                    System.out.println("Too many failed attempts. Please request a new password reset.");
                    return;
                }
            }
        }
        tokenService.removeOldToken(email);

        System.out.println("Please enter your new password.");
        System.out.print(">");
        String newPassword = scanner.nextLine().trim();
        try {
            userService.changePassword(userService.getUserByEmail(email).getUserId(), newPassword);
            System.out.println("Password reset successful. You can now log in with your new password.");
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Password reset failed: " + e.getMessage());
            return;
        }
    }
}
