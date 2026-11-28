package com.smartcity.interfaces;

import com.smartcity.model.Administrator;

import java.util.Optional;

/**
 * Persistence contract for administrator accounts.
 *
 * <p>Implemented by {@link com.smartcity.dao.JdbcAdminRepository}; the service
 * layer depends on this interface only, so switching the storage (JDBC, an ORM,
 * an in-memory stub in tests) never touches business logic.
 *
 * <p>Credentials are stored as a BCrypt hash in {@code password_hash}; the
 * plaintext password never reaches this layer.
 */
public interface AdminRepository {

    /**
     * Looks an administrator up by their unique login name.
     *
     * @param username the login name, matched exactly
     * @return the administrator when one exists, otherwise {@link Optional#empty()}
     */
    Optional<Administrator> findByUsername(String username);

    /**
     * @return {@code true} when at least one administrator account exists —
     *         used by the bootstrap to decide whether first-run setup is needed
     */
    boolean existsAny();

    /**
     * Inserts a new administrator. The generated id is written back onto the
     * supplied object.
     *
     * @throws com.smartcity.exception.DatabaseException when the insert fails
     *         (duplicate username, constraint violation, connectivity, ...)
     */
    void save(Administrator admin);
}
