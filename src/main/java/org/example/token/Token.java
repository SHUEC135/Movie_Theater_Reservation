package org.example.token;

import java.time.LocalDateTime;

public class Token {
    private final String email;
    private final String token;
    private int attempts = 6;
    // When the user puts the wrong token 6 times,
    // the token will be expired and the user needs to request a new token.
    private final LocalDateTime expiryTime;

    public Token(String email, String token, LocalDateTime expiryTime) {
        this.email = email;
        this.token = token;
        this.expiryTime = expiryTime;
    }

    public void reduceAttempts() {
        if (attempts > 0) {
            attempts--;
        }
    }

    public boolean isValid(String inputToken) {
        return token.equals(inputToken) && LocalDateTime.now().isBefore(expiryTime);
    }

    public String getEmail() {
        return email;
    }

    public int getAttempts() {
        return attempts;
    }

    public String getToken() {
        return token;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryTime) || attempts <= 0;
    }

    public boolean isTokenMatch(String inputToken) {
        return token.equals(inputToken);
    }
}
