package org.example.cli.admin;

import org.example.service.TokenService;
import org.example.service.UserService;
import org.example.token.EmailSender;
import org.example.token.Token;
import org.example.user.Role;
import org.example.user.User;

public class EditAdmin {
    private final User user;
    private final UserService userService;
    private final TokenService tokenService;
    private final java.util.Scanner scanner;
    private final EmailSender emailSender;

    public EditAdmin(User user, UserService userService, TokenService tokenService, java.util.Scanner scanner, EmailSender emailSender) {
        this.user = user;
        this.userService = userService;
        this.tokenService = tokenService;
        this.scanner = scanner;
        this.emailSender = emailSender;
    }

    public void start() {
        if (user.getRole() != Role.SUPER_ADMIN) {
            System.out.println("Only super admin can change admin's password.");
            return;
        }

        while (true) {
            System.out.println("=== Edit Admin Menu ===");
            System.out.println("Please select a menu:");
            System.out.println("1. Register a new admin");
            System.out.println("2. Change an admin's password");
            System.out.println("0. Back to Admin Menu");
            System.out.print(">");

            switch (scanner.nextLine().trim()) {
                case "1":
                    registerNewAdmin();
                    break;
                case "2":
                    changeAdminPassword();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
            }
        }
    }

    private void registerNewAdmin() {
        System.out.println("Please enter the email address to register.");
        String email = scanner.nextLine().trim();
        if (userService.isEmailExists(email)) {
            System.out.println("Error: An account with this email already exists.");
            return;
        }
        if (userService.getUserByEmail(email).getRole() == Role.CUSTOMER) {
            System.out.println("This is a custermer account.");
            return;
        }
        userService.createAdmin(email, "defaultPassword", Role.ADMIN);
        System.out.println("Admin registered successfully. The default password is 'defaultPassword");
    }

    private void changeAdminPassword() {
        System.out.println("Please enter the email address of the user who wants to change their password.");
        String email = scanner.nextLine().trim();
        if (!userService.isEmailExists(email)) {
            System.out.println("No admin found with that email.");
            return;
        }
        if (userService.getUserByEmail(email).getRole() == Role.CUSTOMER) {
            System.out.println("This is a custermer account.");
            return;
        }
        resetPassword(email);
    }

    private void resetPassword(String email) {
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
            System.out.println("Password reset successful. The admin can now log in with your new password.");
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Password reset failed: " + e.getMessage());
            return;
        }
    }
}