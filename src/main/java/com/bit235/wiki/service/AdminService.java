package com.bit235.wiki.service;

import com.bit235.wiki.model.Admin;
import com.bit235.wiki.repository.AdminRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for admin accounts. This is where the business rules live:
 * validation, duplicate checking, password hashing and the login check.
 *
 * <p>Why hashing? Storing "1" as "1" means anybody with database access (or a
 * backup file) instantly knows every password. BCrypt stores a one-way hash
 * with a random salt instead. On login we cannot "decrypt" the hash - we hash
 * the submitted password with the same salt and compare the two hashes.</p>
 */
@Service
public class AdminService {

    private final AdminRepository adminRepository;

    /** BCrypt with the default strength of 10. Each hash contains its own salt. */
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /**
     * Creates a new admin account. The plain password is hashed before saving;
     * the plain text never reaches the database.
     *
     * @throws IllegalArgumentException when a field is blank or the username is taken
     */
    public Admin register(String username, String rawPassword) {
        String cleanUsername = username == null ? "" : username.trim();
        if (cleanUsername.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        if (cleanUsername.length() > 50) {
            throw new IllegalArgumentException("Username cannot be longer than 50 characters.");
        }
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        if (adminRepository.findByUsername(cleanUsername).isPresent()) {
            throw new IllegalArgumentException("That username is already registered.");
        }
        Admin admin = new Admin(cleanUsername, passwordEncoder.encode(rawPassword));
        return adminRepository.save(admin);
    }

    /**
     * Checks the submitted credentials against the stored hash.
     *
     * @return the matching admin, or an empty Optional when the login fails
     */
    public Optional<Admin> login(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return Optional.empty();
        }
        return adminRepository.findByUsername(username.trim())
                .filter(admin -> passwordEncoder.matches(rawPassword, admin.getPasswordHash()));
    }

    /** Used by the "Manage accounts" page. */
    public List<Admin> findAll() {
        return adminRepository.findAll();
    }

    public Optional<Admin> findById(Long id) {
        return id == null ? Optional.empty() : adminRepository.findById(id);
    }

    /**
     * Removes an administrator account.
     *
     * <p>Two safety rules: you cannot delete the account you are signed in with
     * (that would log you out mid-session), and the last remaining account is
     * kept so the wiki can always be administered.</p>
     *
     * @throws IllegalArgumentException when one of those rules is broken
     */
    public void delete(Long id, String currentUsername) {
        Admin account = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        if (account.getUsername().equals(currentUsername)) {
            throw new IllegalArgumentException("You cannot delete the account you are signed in with.");
        }
        if (adminRepository.count() <= 1) {
            throw new IllegalArgumentException("At least one administrator must remain.");
        }
        adminRepository.delete(account);
    }

    /** Exposed so the seeder and unit tests can create hashes consistently. */
    public String hashPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
    /** Convenience wrapper used by the unit tests. */
    public boolean matches(String rawPassword, String storedHash) {
        return passwordEncoder.matches(rawPassword, storedHash);
    }

    /**
     * Lets a signed-in administrator change their own password.
     *
     * <p>The current password must be proven first, then the new one is hashed
     * with BCrypt again - the old hash is never reused.</p>
     *
     * @throws IllegalArgumentException when a field is empty, the current
     *                                  password is wrong or the two new
     *                                  passwords do not match
     */
    public void changePassword(String username, String currentPassword,
                               String newPassword, String confirmPassword) {
        Admin admin = adminRepository.findByUsername(username == null ? "" : username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Account not found."));
        if (currentPassword == null || !passwordEncoder.matches(currentPassword, admin.getPasswordHash())) {
            throw new IllegalArgumentException("Your current password is not correct.");
        }
        if (newPassword == null || newPassword.trim().length() < 3) {
            throw new IllegalArgumentException("The new password must be at least 3 characters long.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("The two new passwords do not match.");
        }
        if (passwordEncoder.matches(newPassword, admin.getPasswordHash())) {
            throw new IllegalArgumentException("The new password must be different from the current one.");
        }
        admin.setPasswordHash(passwordEncoder.encode(newPassword));
        adminRepository.save(admin);
    }

}
