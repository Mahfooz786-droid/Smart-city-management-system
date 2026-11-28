package com.smartcity.dao;

import com.smartcity.model.Administrator;
import com.smartcity.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link JdbcAdminRepository} against H2 in PostgreSQL
 * mode — the same schema the production Supabase database uses.
 */
class JdbcAdminRepositoryTest extends AbstractDaoTest {

    private JdbcAdminRepository repository;

    @BeforeEach
    void setUp() {
        repository = new JdbcAdminRepository(db);
    }

    private Administrator admin(String username) {
        return new Administrator(0, username, "Administrator",
                username + "@smartcity.local", PasswordHasher.hash("Adm1n!Bootstrap"));
    }

    @Test
    @DisplayName("save persists an administrator and writes the generated id back")
    void saveAssignsGeneratedId() {
        Administrator admin = admin("root.admin");

        repository.save(admin);

        assertThat(admin.getId()).isPositive();
    }

    @Test
    @DisplayName("findByUsername returns the stored account with its hash")
    void saveAndFindByUsernameRoundTrip() {
        Administrator saved = admin("root.admin");
        repository.save(saved);

        Optional<Administrator> found = repository.findByUsername("root.admin");

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(saved.getId());
        assertThat(found.get().getName()).isEqualTo("Administrator");
        assertThat(found.get().getEmail()).isEqualTo("root.admin@smartcity.local");
        assertThat(PasswordHasher.verify("Adm1n!Bootstrap", found.get().getPasswordHash())).isTrue();
    }

    @Test
    @DisplayName("findByUsername is empty for an unknown account")
    void findByUsernameReturnsEmptyWhenMissing() {
        assertThat(repository.findByUsername("nobody")).isEmpty();
    }

    @Test
    @DisplayName("existsAny reflects the table contents")
    void existsAnyIsFalseThenTrue() {
        assertThat(repository.existsAny()).isFalse();

        repository.save(admin("root.admin"));

        assertThat(repository.existsAny()).isTrue();
    }
}
