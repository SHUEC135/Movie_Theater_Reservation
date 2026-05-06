package org.example.persistence.json;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.example.user.User;
import org.example.user.UserRepository;
import org.example.user.User;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;

public class JsonUserRepository implements UserRepository {
    private final String filename;
    private final Gson gson = GsonFactory.create();

    public JsonUserRepository(String filename) {
        this.filename = filename;
    }

    @Override
    public void saveAll(Collection<User> users) {
        try {
            File file = new File(filename);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();   // creates the directory tree if missing
            }
            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(users, writer);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save", e);
        }
    }

    @Override
    public Collection<User> loadAll() {
        try (FileReader reader = new FileReader(filename)) {
            Type type = new TypeToken<Collection<User>>(){}.getType();
            Collection<User> result = gson.fromJson(reader, type);
            return result != null ? result : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }
}
