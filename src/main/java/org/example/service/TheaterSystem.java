package org.example.service;

import org.example.place.Hall;
import org.example.place.HallRepository;

import java.util.Collection;

public class TheaterSystem {
    private final HallRepository hallRepository;
    private final Collection<Hall> halls;
    private int nextHallNumber;

    public TheaterSystem(HallRepository hallRepository) {
        this.hallRepository = hallRepository;
        this.halls = hallRepository.loadAll();
        this.nextHallNumber = halls.stream()
                .mapToInt(h -> extractNumberFromId(h.getHallId()))
                .max()
                .orElse(0) + 1;
    }

    public Hall createHall(String name, int rows, int columns) {
        String hallId = "HALL-" + nextHallNumber++;
        Hall hall = new Hall(name, hallId, rows, columns);
        halls.add(hall);
        hallRepository.saveAll(halls);
        return hall;
    }

    public int extractNumberFromId(String id) {
        return Integer.parseInt(id.substring("HALL-".length()));
    }

    public Hall getHallFromId(String id) {
        for (Hall hall : halls) {
            if (hall.getHallId().equals(id)) {
                return hall;
            }
        }
        throw new IllegalArgumentException("No hall found with id: " + id);
    }
}
