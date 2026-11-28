package com.smartcity.service;

import com.smartcity.dao.AbstractDaoTest;
import com.smartcity.dao.JdbcAdminRepository;
import com.smartcity.exception.AdminSetupException;
import com.smartcity.model.Administrator;
import com.smartcity.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests for first-run administrator provisioning against H2 (PostgreSQL mode).
 */
class AdminBootstrapTest extends AbstractDaoTest {

    private static final String STRONG_PASSWORD = "Adm1n!Bootstrap";

    private JdbcAdminRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JdbcAdminRepository(db);
    }

    @Test
    @DisplayName("creates the administrator from the supplied credentials")
    void createsAdminWhenTableIsEmpty() {
        new AdminBootstrap(repository, "root.admin", STRONG_PASSWORD).run();

        assertThat(repository.existsAny()).isTrue();
        Administrator saved = repository.findByUsername("root.admin").orElseThrow();
        // Stored as a BCrypt hash, never plaintext.
        assertThat(saved.getPasswordHash()).isNotEqualTo(STRONG_PASSWORD);
        assertThat(saved.getPasswordHash()).startsWith("$2a$12$");
        assertThat(PasswordHasher.verify(STRONG_PASSWORD, saved.getPasswordHash())).isTrue();
        // ...and the account can actually log in.
        assertThat(new AdminAuthService(repository).login("root.admin", STRONG_PASSWORD).getId())
                .isEqualTo(saved.getId());
    }

    @Test
    @DisplayName("rejects a password shorter than the policy minimum")
    void rejectsShortPassword() {
        assertThatThrownBy(() -> new AdminBootstrap(repository, "root.admin", "Adm1n!").run())
                .isInstanceOf(AdminSetupException.class)
                .hasMessageContaining("at least 12 characters");

        assertThat(repository.existsAny()).isFalse();
    }

    @Test
    @DisplayName("rejects a long but weak password (no digit or symbol)")
    void rejectsWeakPassword() {
        assertThatThrownBy(() -> new AdminBootstrap(repository, "root.admin", "onlylowercaseletters").run())
                .isInstanceOf(AdminSetupException.class)
                .hasMessageContaining("too weak");

        assertThat(repository.existsAny()).isFalse();
    }

    @Test
    @DisplayName("fails with a clear message when the variables are missing")
    void rejectsMissingCredentials() {
        assertThatThrownBy(() -> new AdminBootstrap(repository, null, null).run())
                .isInstanceOf(AdminSetupException.class)
                .hasMessageContaining(AdminBootstrap.ENV_USERNAME);
    }

    @Test
    @DisplayName("does nothing when an administrator already exists")
    void doesNothingWhenAdminExists() {
        new AdminBootstrap(repository, "root.admin", STRONG_PASSWORD).run();

        // Second run: different (even invalid) values must not create or change anything.
        new AdminBootstrap(repository, "second.admin", null).run();

        assertThat(repository.findByUsername("root.admin")).isPresent();
        assertThat(repository.findByUsername("second.admin")).isEmpty();
    }
}
