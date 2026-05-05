package org.example.user;

import org.mindrot.jbcrypt.BCrypt;

public class User {
    private final String userId;
    private final String email;
    private String hashedPassword;
    private final Role role;

    public User(String userId, String email, String hashedPassword, Role role) {
        this.userId = userId;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }
    public String getEmail() {
        return email;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public Role getRole() {
        return role;
    }

    public void changePassword(String newHashedPassword) {
        this.hashedPassword = newHashedPassword;
    }

    public boolean verifyPassword(String inputPassword) {
        return BCrypt.checkpw(inputPassword, this.hashedPassword);
    }
}
