package org.example.user;

import org.mindrot.jbcrypt.BCrypt;

public class User {
    private final String email;
    private String hashedPassword;
    private final Role role;

    public User(String email, String hashedPassword, Role role) {
        this.email = email;
        this.hashedPassword = BCrypt.hashpw(hashedPassword, BCrypt.gensalt());
        this.role = role;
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

    public void setHashedPassword(String newPassword) {
        this.hashedPassword = BCrypt.hashpw(hashedPassword, BCrypt.gensalt());
        System.out.println("Password has been reset successfully!");
    }

    public boolean verifyPassword(String inputPassword) {
        return BCrypt.checkpw(inputPassword, this.hashedPassword);
    }
}
