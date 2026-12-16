package com.bit235.wiki.service;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * JUnit tests for the most important authentication logic: password hashing
 * and the login check.
 *
 * <p>The repository is mocked with Mockito, so these tests run without a
 * database and without starting the web server.</p>
 */
@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private AdminRepository adminRepository;

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(adminRepository);
    }

    @Test
    @DisplayName("register() stores a BCrypt hash, never the plain password")
    void registerStoresHashedPassword() {
        when(adminRepository.findByUsername("1")).thenReturn(Optional.empty());
        when(adminRepository.save(any(Admin.class))).thenAnswer(call -> call.getArgument(0));

        Admin saved = adminService.register("1", "1");

        // The stored value must not equal the plain password ...
        assertNotEquals("1", saved.getPasswordHash());
        // ... it must be a BCrypt hash ("$2a$10$...").
        assertTrue(saved.getPasswordHash().startsWith("$2"));
        // ... and the hash must still verify the original password.
        assertTrue(adminService.matches("1", saved.getPasswordHash()));
    }

    @Test
    @DisplayName("register() rejects a username that already exists")
    void registerRejectsDuplicateUsername() {
        when(adminRepository.findByUsername("1"))
                .thenReturn(Optional.of(new Admin("1", "$2a$10$abcdefghijklmnopqrstuv")));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> adminService.register("1", "secret"));

        assertTrue(error.getMessage().contains("already registered"));
    }

    @Test
    @DisplayName("login() succeeds when the password matches the stored hash")
    void loginSucceedsWithCorrectPassword() {
        Admin stored = new Admin("1", new BCryptPasswordEncoder().encode("1"));
        when(adminRepository.findByUsername("1")).thenReturn(Optional.of(stored));

        assertTrue(adminService.login("1", "1").isPresent());
    }

    @Test
    @DisplayName("login() fails when the password is wrong")
    void loginFailsWithWrongPassword() {
        Admin stored = new Admin("1", new BCryptPasswordEncoder().encode("1"));
        when(adminRepository.findByUsername("1")).thenReturn(Optional.of(stored));

        assertFalse(adminService.login("1", "not-the-password").isPresent());
    }

    @Test
    @DisplayName("login() fails for an unknown username")
    void loginFailsForUnknownUser() {
        when(adminRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertFalse(adminService.login("ghost", "whatever").isPresent());
    }

    @Test
    @DisplayName("changePassword() re-hashes the new password, so the old one stops working")
    void changePasswordReplacesTheHash() {
        Admin stored = new Admin("1", new BCryptPasswordEncoder().encode("old-pass"));
        when(adminRepository.findByUsername("1")).thenReturn(Optional.of(stored));
        when(adminRepository.save(any(Admin.class))).thenAnswer(call -> call.getArgument(0));

        adminService.changePassword("1", "old-pass", "new-pass", "new-pass");

        assertTrue(adminService.matches("new-pass", stored.getPasswordHash()));
        assertFalse(adminService.matches("old-pass", stored.getPasswordHash()));
    }

    @Test
    @DisplayName("changePassword() refuses a wrong current password")
    void changePasswordRejectsWrongCurrentPassword() {
        Admin stored = new Admin("1", new BCryptPasswordEncoder().encode("old-pass"));
        when(adminRepository.findByUsername("1")).thenReturn(Optional.of(stored));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> adminService.changePassword("1", "typo", "new-pass", "new-pass"));

        assertTrue(error.getMessage().contains("current password"));
    }

    @Test
    @DisplayName("changePassword() refuses when the two new passwords differ")
    void changePasswordRejectsMismatch() {
        Admin stored = new Admin("1", new BCryptPasswordEncoder().encode("old-pass"));
        when(adminRepository.findByUsername("1")).thenReturn(Optional.of(stored));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> adminService.changePassword("1", "old-pass", "new-pass", "different"));

        assertTrue(error.getMessage().contains("do not match"));
    }
}