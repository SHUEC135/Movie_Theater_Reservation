package org.example.service;

import org.example.place.Hall;
import org.example.place.HallRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HallService {
    private static final String HALL_ID_PREFIX = "HALL-";

    private final HallRepository hallRepository;
    private final Map<String, Hall> halls;
    private int nextHallNumber;

    public HallService(HallRepository hallRepository) {
        this.hallRepository = hallRepository;
        this.halls = new HashMap<>();
        for (Hall h : hallRepository.loadAll()) {
            halls.put(h.getHallId(), h);
        }
        this.nextHallNumber = halls.values().stream()
                .mapToInt(h -> extractNumberFromId(h.getHallId()))
                .max().orElse(0) + 1;
    }

    public Hall createHall(String name, int rows, int columns) {
        String id = HALL_ID_PREFIX + nextHallNumber++;
        Hall hall = new Hall(name, id, rows, columns);
        halls.put(id, hall);
        hallRepository.saveAll(halls.values());
        return hall;
    }

    public Hall getHallById(String id) {
        Hall hall = halls.get(id);
        if (hall == null) {
            throw new IllegalArgumentException("No hall found with id: " + id);
        }
        return hall;
    }

    public boolean isHallNameExists(String name) {
        for (Hall h : halls.values()) {
            if (h.getName().equalsIgnoreCase(name)) {
                return true;

            }
        }
        return false;
    }

    public List<Hall> getAllHalls() {
        return List.copyOf(halls.values());
    }

    private static int extractNumberFromId(String id) {
        return Integer.parseInt(id.substring(HALL_ID_PREFIX.length()));
    }
}