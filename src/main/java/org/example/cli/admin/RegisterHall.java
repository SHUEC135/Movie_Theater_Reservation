package org.example.cli.admin;

import org.example.service.*;
import org.example.token.EmailSender;
import org.example.user.User;

import java.util.Scanner;

public class RegisterHall {
    private final HallService hallService;
    private final Scanner scanner;

    public RegisterHall(HallService hallService, Scanner scanner) {
        this.hallService = hallService;
        this.scanner = scanner;
    }

    public void start() {
        String name;
        int row;
        int column;

        while (true) {
            System.out.println("Please enter the name of the new hall (or '0' to cancel).");
            System.out.print(">"); // Changed to print() so the user types next to the arrow
            name = scanner.nextLine().trim();

            if (name.equals("0")) {
                System.out.println("Registration cancelled.");
                return;
            }

            if (name.isEmpty()) {
                System.out.println("Error: Hall name cannot be empty. Please try again.");
                continue;
            }

            if (hallService.isHallNameExists(name)) {
                System.out.println("Error: A hall with this name already exists. Please try again.");
                continue;
            }

            break;
        }

        while (true) {
            System.out.println("Please enter the number of rows in the hall.");
            System.out.print(">");
            String rowString = scanner.nextLine().trim();
            try {
                row = Integer.parseInt(rowString);
                if (row <= 0) {
                    System.out.println("Error: Number of rows must be a positive integer. Please try again.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number for the number of rows. Please try again.");
            }
        }

        while (true) {
            System.out.println("Please enter the number of columns in the hall.");
            System.out.print(">");
            String columnString = scanner.nextLine().trim();
            try {
                column = Integer.parseInt(columnString);
                if (column <= 0) {
                    System.out.println("Error: Number of columns must be a positive integer. Please try again.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number for the number of columns. Please try again.");
            }
        }

        hallService.createHall(name, row, column);
        System.out.println("Hall registered successfully.");
    }
}
