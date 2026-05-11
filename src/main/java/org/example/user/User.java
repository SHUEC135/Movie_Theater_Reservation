package org.example.user;

import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.Period;

public class User {
    private final String userId;
    private final String email;
    private String hashedPassword;
    private final Role role;
    private final LocalDate dateOfBirth;
    private boolean mustChangePassword;

    // Constructor for customers
    public User(String userId, String email, String hashedPassword, Role role, LocalDate dateOfBirth) {
        this.userId = userId;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.role = role;
        this.dateOfBirth = dateOfBirth;
        this.mustChangePassword = false;
    }

    // Constructor for admins
    public User(String userId, String email, String hashedPassword, Role role) {
        this.userId = userId;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.role = role;
        this.dateOfBirth = null;
        this.mustChangePassword = true;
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

    public int getCurrentAge() {
        if (dateOfBirth == null) {
            throw new UnsupportedOperationException("Age is not applicable for admin users.");
        }
        return Period.between(this.dateOfBirth, LocalDate.now()).getYears();
    }

    public void changePassword(String newHashedPassword) {
        this.hashedPassword = newHashedPassword;
    }

    public boolean verifyPassword(String inputPassword) {
        return BCrypt.checkpw(inputPassword, this.hashedPassword);
    }

    public boolean getMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }
}
