package org.example.service;

import org.example.user.Role;
import org.example.user.User;
import org.example.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserService(userRepository);
    }

    @Test
    void testIsEmailExists_ExistingEmail_ReturnsTrue() {
        User user = new User("USER-1", "test@example.com", "hashedPassword", Role.CUSTOMER);
        when(userRepository.loadAll()).thenReturn(List.of(user));

        boolean result = userService.isEmailExists("test@example.com");

        assertTrue(result, "Should return true for existing email");
    }

    @Test
    void testIsEmailExists_NonExistingEmail_ReturnsFalse() {
        when(userRepository.loadAll()).thenReturn(List.of());
        boolean result = userService.isEmailExists("new@example.com");

        assertFalse(result, "Should return false for non-existing email");
    }

    @Test
    void testIsEmailExists_NullEmail_ReturnsFalse() {
        when(userRepository.loadAll()).thenReturn(List.of());
        boolean result = userService.isEmailExists(null);
        assertFalse(result, "Should return false for null email");
    }
}