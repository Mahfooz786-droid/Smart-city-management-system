package com.smartcity.service;

import com.smartcity.exception.AuthenticationException;
import com.smartcity.exception.ValidationException;
import com.smartcity.interfaces.AdminRepository;
import com.smartcity.model.Administrator;
import com.smartcity.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for {@link AdminAuthService}. A tiny in-memory
 * {@link AdminRepository} keeps the tests focused on authentication logic
 * (the JDBC path is covered by {@link com.smartcity.dao.JdbcAdminRepositoryTest}).
 */
class AdminAuthServiceTest {

    private static final String PASSWORD = "Adm1n!Bootstrap";

    /** Minimal in-memory stand-in for the persistence layer. */
    private static final class InMemoryAdminRepository implements AdminRepository {
        private final Map<String, Administrator> byUsername = new HashMap<>();

        @Override
        public Optional<Administrator> findByUsername(String username) {
            return Optional.ofNullable(byUsername.get(username));
        }

        @Override
        public boolean existsAny() {
            return !byUsername.isEmpty();
        }

        @Override
        public void save(Administrator admin) {
            admin.setId(byUsername.size() + 1);
            byUsername.put(admin.getUsername(), admin);
        }
    }

    private AdminAuthService service;

    @BeforeEach
    void setUp() {
        InMemoryAdminRepository repo = new InMemoryAdminRepository();
        repo.save(new Administrator(0, "root.admin", "Administrator",
                "root.admin@smartcity.local", PasswordHasher.hash(PASSWORD)));
        service = new AdminAuthService(repo);
    }

    @Test
    @DisplayName("a known username with the right password authenticates")
    void loginSucceedsWithCorrectPassword() {
        Administrator admin = service.login("root.admin", PASSWORD);

        assertThat(admin.getUsername()).isEqualTo("root.admin");
        assertThat(admin.getId()).isPositive();
    }

    @Test
    @DisplayName("a wrong password fails with the generic auth error")
    void loginFailsWithWrongPassword() {
        assertThatThrownBy(() -> service.login("root.admin", "Wr0ng-Only!Pass"))
                .isInstanceOf(AuthenticationException.class)
                .hasMessage(AuthenticationException.GENERIC_MESSAGE);
    }

    @Test
    @DisplayName("an unknown username fails with the same generic error")
    void loginFailsForUnknownUsername() {
        assertThatThrownBy(() -> service.login("ghost", PASSWORD))
                .isInstanceOf(AuthenticationException.class)
                .hasMessage(AuthenticationException.GENERIC_MESSAGE);
    }

    @Test
    @DisplayName("blank credentials are rejected as validation errors")
    void loginRejectsBlankInput() {
        assertThatThrownBy(() -> service.login("  ", PASSWORD))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> service.login("root.admin", ""))
                .isInstanceOf(ValidationException.class);
    }
}
