package com.smartcity.service;

import com.smartcity.exception.AuthenticationException;
import com.smartcity.exception.ValidationException;
import com.smartcity.interfaces.AdminRepository;
import com.smartcity.model.Administrator;
import com.smartcity.security.PasswordHasher;

import java.util.Optional;

/**
 * Administrator authentication against the {@code admins} table.
 *
 * <p>No credential of any kind lives in this class: the account is loaded by
 * username through {@link AdminRepository}, the stored BCrypt hash is verified
 * with {@link PasswordHasher}, and every failure surfaces as the same generic
 * {@link AuthenticationException} (no account enumeration).
 *
 * <p>The <b>first</b> administrator is created once, from environment
 * variables, by {@link AdminBootstrap} — never by a row with a published
 * password in the seed data.
 */
public class AdminAuthService {

    private final AdminRepository adminRepository;

    public AdminAuthService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    /**
     * Authenticates an administrator.
     *
     * @param username the login name
     * @param password the plaintext candidate password
     * @return the authenticated {@link Administrator} (with its database id)
     * @throws ValidationException     when username or password is blank
     * @throws AuthenticationException with a generic message on any failed login
     */
    public Administrator login(String username, String password) {
        requireNonBlank(username, "Username");
        requireNonBlank(password, "Password");

        Optional<Administrator> found = adminRepository.findByUsername(username);
        if (found.isEmpty()) {
            // Same generic message as a wrong password: never reveal which part failed.
            throw new AuthenticationException();
        }

        Administrator admin = found.get();
        if (!PasswordHasher.verify(password, admin.getPasswordHash())) {
            throw new AuthenticationException();
        }
        return admin;
    }

    private static void requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(name + " is required.");
        }
    }
}
