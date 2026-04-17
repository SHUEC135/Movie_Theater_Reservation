package org.example.user;

import java.util.HashMap;
import java.util.Map;

public class UserManager {
    private Map<String, User> users = new HashMap<>();

    public void addUser(String email, User user) {
        users.put(email, user);
    }

    public boolean isEmailExists(String email) {
        return users.containsKey(email);
    }

    public User getUser(String email) {
        return users.get(email);
    }
}
