package org.example.persistence.json;

import org.example.place.Hall;
import org.example.place.HallRepository;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;


import java.util.Collection;

public class JsonHallRepository implements HallRepository {
    private final String filename;
    private final Gson gson = GsonFactory.create();

    public JsonHallRepository(String filename) {
        this.filename = filename;
    }

    @Override
    public void saveAll(Collection<Hall> halls) {
        try {
            File file = new File(filename);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileWriter writer = new FileWriter(filename)) {
                gson.toJson(halls, writer);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save", e);
        }
    }

    @Override
    public Collection<Hall> loadAll() {
        try (FileReader reader = new FileReader(filename)) {
            Type type = new TypeToken<Collection<Hall>>(){}.getType();
            Collection<Hall> result = gson.fromJson(reader, type);
            return result != null ? result : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }
}
