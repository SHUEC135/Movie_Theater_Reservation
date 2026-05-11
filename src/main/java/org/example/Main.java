package org.example;

import org.example.cli.ConsoleApp;
import org.example.movie.Movie;
import org.example.movie.MovieRepository;
import org.example.persistence.json.*;
import org.example.place.Hall;
import org.example.place.HallRepository;
import org.example.reservation.Reservation;
import org.example.reservation.ReservationRepository;
import org.example.screening.Screening;
import org.example.screening.ScreeningRepository;
import org.example.service.*;
import org.example.token.EmailSender;
import org.example.token.TokenRepository;
import org.example.user.Role;
import org.example.user.User;
import org.example.user.UserRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        HallRepository hallRepo = new JsonHallRepository("data/halls.json");
        MovieRepository movieRepo = new JsonMovieRepository("data/movies.json");
        ScreeningRepository screeningRepo = new JsonScreeningRepository("data/screenings.json");
        UserRepository userRepo = new JsonUserRepository("data/users.json");
        ReservationRepository reservationRepo = new JsonReservationRepository("data/reservations.json");
        TokenRepository tokenRepo = new JsonTokenRepository("data/tokens.json");

        HallService hallService = new HallService(hallRepo);
        MovieService movieService = new MovieService(movieRepo);
        ScreeningService screeningService = new ScreeningService(screeningRepo, hallService, movieService);
        UserService userService = new UserService(userRepo);
        ReservationService reservationService = new ReservationService(
                reservationRepo, screeningService, userService, hallService);
        TokenService tokenService = new TokenService(tokenRepo, userService);

        seedAdminIfNeeded(userService);

        Scanner scanner = new Scanner(System.in);
        EmailSender emailSender = new EmailSender();

        ConsoleApp app = new ConsoleApp(
                hallService, movieService, screeningService,
                userService, reservationService, tokenService, scanner, emailSender
        );
        app.start();
    }

    public static void seedAdminIfNeeded(UserService userService) {
        if (userService.isEmpty()) {
            userService.createUser("admin@theater.com", "admin", Role.ADMIN);
            System.out.println("Seeded admin: admin@theater.com / admin");
        }
    }
}
