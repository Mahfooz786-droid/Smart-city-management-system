package com.smartcity.dao;

import com.smartcity.config.DatabaseConfig;
import com.smartcity.exception.DatabaseException;
import com.smartcity.interfaces.AdminRepository;
import com.smartcity.model.Administrator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

/**
 * JDBC implementation of {@link AdminRepository} backed by the {@code admins}
 * table (see {@code database/schema.sql}).
 *
 * <p>Follows the same conventions as {@link JdbcCitizenRepository}:
 * <ul>
 *   <li>one short-lived {@link Connection} per call, from {@link DatabaseConfig};</li>
 *   <li>every statement is a parameterised {@link PreparedStatement};</li>
 *   <li>{@code try-with-resources} closes Connection, PreparedStatement and
 *       ResultSet even when a call throws;</li>
 *   <li>{@link SQLException} is wrapped in {@link DatabaseException} — callers
 *       never mistake a failure for an empty result.</li>
 * </ul>
 *
 * <p>Only the BCrypt hash is stored and read; no method here ever sees a
 * plaintext password.
 */
public class JdbcAdminRepository implements AdminRepository {

    private final DatabaseConfig db;

    public JdbcAdminRepository(DatabaseConfig db) {
        this.db = db;
    }

    @Override
    public Optional<Administrator> findByUsername(String username) {
        final String sql = "SELECT admin_id, username, name, email, password_hash " +
                           "FROM admins WHERE username = ?";
        try (Connection con = db.openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load administrator by username.", e);
        }
    }

    @Override
    public boolean existsAny() {
        // LIMIT 1 keeps the probe cheap even as the table grows.
        final String sql = "SELECT 1 FROM admins LIMIT 1";
        try (Connection con = db.openConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to check for existing administrators.", e);
        }
    }

    @Override
    public void save(Administrator admin) {
        final String sql = "INSERT INTO admins (username, name, email, password_hash) " +
                           "VALUES (?, ?, ?, ?)";
        try (Connection con = db.openConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, admin.getUsername());
            ps.setString(2, admin.getName());
            ps.setString(3, admin.getEmail());
            ps.setString(4, admin.getPasswordHash());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    admin.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            // The message deliberately omits the hash and the password.
            throw new DatabaseException(
                    "Failed to insert administrator '" + admin.getUsername() + "'.", e);
        }
    }

    /** Maps one JDBC row into a typed {@link Administrator}. */
    private Administrator mapRow(ResultSet rs) throws SQLException {
        return new Administrator(
                rs.getInt("admin_id"),
                rs.getString("username"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("password_hash")
        );
    }
}
