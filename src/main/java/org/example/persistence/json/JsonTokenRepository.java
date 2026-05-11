package org.example.persistence.json;

import org.example.token.Token;
import org.example.token.TokenRepository;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;


import java.util.Collection;

public class JsonTokenRepository implements TokenRepository {
    private final String filename;
    private final Gson gson = GsonFactory.create();

    public JsonTokenRepository(String filename) {
        this.filename = filename;
    }

    @Override
    public void saveAll(Collection<Token> tokens) {
        try {
            File file = new File(filename);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileWriter writer = new FileWriter(filename)) {
                gson.toJson(tokens, writer);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save", e);
        }
    }

    @Override
    public Collection<Token> loadAll() {
        try (FileReader reader = new FileReader(filename)) {
            Type type = new TypeToken<Collection<Token>>(){}.getType();
            Collection<Token> result = gson.fromJson(reader, type);
            return result != null ? result : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }
}
