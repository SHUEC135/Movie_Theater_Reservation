package org.example.persistence.json;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.example.reservation.Reservation;
import org.example.reservation.ReservationRepository;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;

public class JsonReservationRepository implements ReservationRepository {
    private final String filename;
    private final Gson gson = GsonFactory.create();

    public JsonReservationRepository(String filename) {
        this.filename = filename;
    }

    @Override
    public void saveAll(Collection<Reservation> reservations) {
        try {
            File file = new File(filename);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();   // creates the directory tree if missing
            }
            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(reservations, writer);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save", e);
        }
    }

    @Override
    public Collection<Reservation> loadAll() {
        try (FileReader reader = new FileReader(filename)) {
            Type type = new TypeToken<Collection<Reservation>>(){}.getType();
            Collection<Reservation> result = gson.fromJson(reader, type);
            return result != null ? result : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }
}
