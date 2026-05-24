package org.example.service;

import org.example.user.Role;
import org.example.user.User;
import org.example.user.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserService {
    public static final String USER_ID_PREFIX = "USER-";

    private final UserRepository userRepository;
    private final Map<String, User> users = new HashMap<>();
    private int nextUserNumber;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        for (User u : userRepository.loadAll()) {
            users.put(u.getUserId(), u);
        }
        this.nextUserNumber = users.values().stream()
                .mapToInt(u -> extractNumberFromId(u.getUserId()))
                .max().orElse(0) + 1;
    }

    public User createCustomer(String email, String plainPassword, Role role, LocalDate dateOfBirth) {
        if (role != Role.CUSTOMER) {
            throw new IllegalArgumentException("Role must be CUSTOMER for this method.");
        }
        if (isEmailExists(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
        String id = USER_ID_PREFIX + nextUserNumber++;
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        User user = new User(id, email, hashedPassword, role, dateOfBirth);
        users.put(id, user);
        userRepository.saveAll(users.values());
        return user;
    }

    public User createAdmin(String email, String plainPassword, Role role) {
        if (role == Role.CUSTOMER) {
            throw new IllegalArgumentException("Role must be ADMIN or SUPER_ADMIN for this method.");
        }
        if (isEmailExists(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
        String id = USER_ID_PREFIX + nextUserNumber++;
        String hashedPassword = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        User user = new User(id, email, hashedPassword, role);
        users.put(id, user);
        userRepository.saveAll(users.values());
        return user;
    }


    public boolean isEmailExists(String email) {
        for (User user : users.values()) {
            if (user.getEmail().equals(email)) {
                return true;
            }
        }
        return false;
    }

    public void changePassword(String userId, String newPassword) {
        User user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("No user found with id: " + userId);
        }
        String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        user.changePassword(hashedPassword);
        user.setMustChangePassword(false);
        userRepository.saveAll(users.values());
    }

    public User getUserById (String id) {
        User user = users.get(id);
        return user;
    }

    public User getUserByEmail(String email) {
        return users.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    public User login(String email, String plainPassword) {
        User user = users.values().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!user.verifyPassword(plainPassword)) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return user;
    }

    public boolean verifyPassword(String email, String inputPassword) {
        User user = getUserByEmail(email);
        if (user == null) {
            return false;
        }
        return user.verifyPassword(inputPassword);
    }

    public boolean isSuperAdminEmpty() {
        List<User> admins = users.values().stream()
                .filter(u -> u.getRole() == Role.SUPER_ADMIN)
                .toList();
        return admins.isEmpty();
    }

    public static int extractNumberFromId(String id) {
        return Integer.parseInt(id.substring(USER_ID_PREFIX.length()));
    }
}
