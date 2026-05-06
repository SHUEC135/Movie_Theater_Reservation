package org.example;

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
import org.example.user.Role;
import org.example.user.User;
import org.example.user.UserRepository;

import java.time.Duration;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        HallRepository hallRepo = new JsonHallRepository("data/halls.json");
        MovieRepository movieRepo = new JsonMovieRepository("data/movies.json");
        ScreeningRepository screeningRepo = new JsonScreeningRepository("data/screenings.json");
        UserRepository userRepo = new JsonUserRepository("data/users.json");
        ReservationRepository reservationRepo = new JsonReservationRepository("data/reservations.json");

        HallService hallService = new HallService(hallRepo);
        MovieService movieService = new MovieService(movieRepo);
        ScreeningService screeningService = new ScreeningService(screeningRepo, hallService, movieService);
        UserService userService = new UserService(userRepo);
        ReservationService reservationService = new ReservationService(
                reservationRepo, screeningService, userService, hallService);

        Hall h = hallService.createHall("Main Hall", 10, 10);
        Movie m = movieService.createMovie("Inception", Duration.ofMinutes(148));
        // ... etc.
        System.out.println("Created: " + h.getHallId() + ", " + m.getMovieId());
    }
}
