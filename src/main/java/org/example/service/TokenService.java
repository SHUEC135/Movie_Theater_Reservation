package org.example.service;

import org.example.token.Token;
import org.example.token.TokenRepository;


import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class TokenService {
    private final TokenRepository tokenRepository;
    private final UserService userService;

    private final Map<String, Token> tokens;

    public TokenService(TokenRepository tokenRepository, UserService userService) {
        this.tokenRepository = tokenRepository;
        this.userService = userService;
        this.tokens = new HashMap<>();
        for (Token t : tokenRepository.loadAll()) {
            if (!t.isExpired()) {
                tokens.put(t.getEmail(), t);
            }
        }
    }

    public void removeOldToken (String email) {
        if (tokens.containsKey(email)) {
            tokens.remove(email);
             tokenRepository.saveAll(tokens.values());
        }
    }


    public Token createToken(String email, LocalDateTime expiryMinutes) {
        userService.getUserByEmail(email);
        removeOldToken(email);
        Token newToken = new Token(email, generateToken(), expiryMinutes);
        tokens.put(email, newToken);
        tokenRepository.saveAll(tokens.values());
        return newToken;
    }

    public String generateToken() {
        SecureRandom random = new SecureRandom();
        int code = random.nextInt(1000000);
        return String.format("%06d", code);
    }

    public boolean validateToken(String email, String inputToken) {
        if (!tokens.containsKey(email)) {
            return false;
        }
        Token token = tokens.get(email);
        if (token.isExpired()) {
            tokens.remove(email);
            tokenRepository.saveAll(tokens.values());
            return false;
        }
        boolean isValid = token.isValid(inputToken);
        if (!isValid) {
            token.reduceAttempts();
            if (token.isExpired()) {
                tokens.remove(email);
            }
            tokenRepository.saveAll(tokens.values());
        }
        return isValid;
    }

    public boolean isValid(String email, String token) {
        if (!tokens.containsKey(email)) {
            throw new IllegalArgumentException("No token found for email: " + email);
        }
        if (tokens.get(email).isExpired()) {
            tokens.remove(email);
            tokenRepository.saveAll(tokens.values());
            throw new IllegalArgumentException("Token has expired for email: " + email);
        }
        return tokens.get(email).isTokenMatch(token);
    }
}
