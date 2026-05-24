package org.example.user;

import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.time.LocalDate;
import java.time.Period;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void customerGettersAndAgeAndMustChangePassword() {
        // Arrange
        String userId = "USER-100";
        String email = "customer@example.com";
        String plainPassword = "s3cr3t";
        String hashed = BCrypt.hashpw(plainPassword, BCrypt.gensalt());
        Role role = Role.CUSTOMER;
        LocalDate dob = LocalDate.now().minusYears(30).minusDays(5); // ~30 years old

        User customer = new User(userId, email, hashed, role, dob);

        // Act & Assert
        assertEquals(userId, customer.getUserId());
        assertEquals(email, customer.getEmail());
        assertEquals(hashed, customer.getHashedPassword(), "Hashed password should be stored as provided");
        assertEquals(role, customer.getRole());

        int expectedAge = Period.between(dob, LocalDate.now()).getYears();
        assertEquals(expectedAge, customer.getCurrentAge(), "getCurrentAge() should return correct age");

        // Customer constructor should set mustChangePassword to false by default
        assertFalse(customer.getMustChangePassword(), "Customer mustChangePassword should be false initially");
    }

    @Test
    void verifyPasswordAndChangePassword() {
        // Arrange
        String userId = "USER-200";
        String email = "verify@example.com";
        String initialPlain = "initialPass";
        String initialHashed = BCrypt.hashpw(initialPlain, BCrypt.gensalt());
        User user = new User(userId, email, initialHashed, Role.CUSTOMER, LocalDate.now().minusYears(25));

        // verify correct password works
        assertTrue(user.verifyPassword(initialPlain), "verifyPassword should return true for correct password");
        assertFalse(user.verifyPassword("wrongpass"), "verifyPassword should return false for incorrect password");

        // Act: change password (User.changePassword expects hashed password in this codebase)
        String newPlain = "newSecret";
        String newHashed = BCrypt.hashpw(newPlain, BCrypt.gensalt());
        user.changePassword(newHashed);

        // Assert: hashed updated and verifyPassword works with new plaintext
        assertEquals(newHashed, user.getHashedPassword(), "Hashed password should be updated after changePassword");
        assertTrue(user.verifyPassword(newPlain), "verifyPassword should succeed with new password");
        assertFalse(user.verifyPassword(initialPlain), "old password should no longer verify");
    }

    @Test
    void adminMustChangePasswordFlagAndSetter() {
        // Arrange
        String userId = "ADMIN-1";
        String email = "admin@example.com";
        String hashed = BCrypt.hashpw("adminPass", BCrypt.gensalt());

        // Use admin constructor (no dateOfBirth)
        User admin = new User(userId, email, hashed, Role.ADMIN);

        // Admin constructor should set mustChangePassword = true
        assertTrue(admin.getMustChangePassword(), "Admin mustChangePassword should be true initially");

        // Act: set to false
        admin.setMustChangePassword(false);

        // Assert
        assertFalse(admin.getMustChangePassword(), "setMustChangePassword should change the flag");
    }
}