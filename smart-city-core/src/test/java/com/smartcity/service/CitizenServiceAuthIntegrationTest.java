package com.smartcity.service;

import com.smartcity.dao.AbstractDaoTest;
import com.smartcity.exception.AuthenticationException;
import com.smartcity.exception.NotFoundException;
import com.smartcity.exception.ValidationException;
import com.smartcity.model.Citizen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CitizenServiceAuthIntegrationTest extends AbstractDaoTest {

    /**
     * Test-only credentials. The production seed deliberately contains no known
     * password, so tests register their own account with values declared here.
     */
    private static final String TEST_PASSWORD = "T3st-0nly!Passphrase";
    private static final String TEST_PASSWORD_ALT = "T3st-0nly!Second";

    private CitizenService citizenService;
    private CitizenAuthService authService;

    @BeforeEach
    void setUpServices() {
        ServiceFactory factory = new ServiceFactory(db);
        citizenService = factory.citizenService();
        authService = factory.citizenAuthService();
    }

    @Test
    void addCitizen_hashesPasswordAndAllowsLogin() {
        Citizen created = citizenService.addCitizen(
                "Kiran Rao", "Kiran@Example.com", "9876501234", TEST_PASSWORD, "22 Residency Rd");

        assertThat(created.getEmail()).isEqualTo("kiran@example.com");
        assertThat(created.getPasswordHash()).startsWith("$2a$12$");

        Citizen loggedIn = authService.login("kiran@example.com", TEST_PASSWORD);
        assertThat(loggedIn.getId()).isEqualTo(created.getId());
    }

    @Test
    void addCitizen_rejectsDuplicateEmail() {
        citizenService.addCitizen("A", "dup@example.com", "9876543210", TEST_PASSWORD, "Addr 1");
        assertThatThrownBy(() ->
                citizenService.addCitizen("B", "dup@example.com", "9123456789", TEST_PASSWORD_ALT, "Addr 2"))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void loginSucceedsWithCorrectPassword_forRegisteredCitizen() {
        // The seed has no published passwords any more, so register with a
        // test-only password and prove the same credential logs in.
        citizenService.addCitizen("Seed Free", "seedfree@example.com", "9000000001",
                TEST_PASSWORD, "1 Test Lane");

        Citizen c = authService.login("seedfree@example.com", TEST_PASSWORD);

        assertThat(c.getName()).isEqualTo("Seed Free");
    }

    @Test
    void loginFailsWithWrongPassword_returnsGenericMessage() {
        loadSeedData();
        assertThatThrownBy(() -> authService.login("aarav@example.com", "Wr0ng-Only!Pass"))
                .isInstanceOf(AuthenticationException.class)
                .hasMessage(AuthenticationException.GENERIC_MESSAGE);
    }

    @Test
    void loginFailsForUnknownEmail_returnsGenericMessage() {
        assertThatThrownBy(() -> authService.login("nobody@example.com", TEST_PASSWORD))
                .isInstanceOf(AuthenticationException.class)
                .hasMessage(AuthenticationException.GENERIC_MESSAGE);
    }

    @Test
    void updateCitizen_updatesProfileFields() {
        loadSeedData();
        citizenService.updateCitizen(1, "Aarav S.", "aarav@example.com", "9876543211", "New Addr");
        Citizen updated = citizenService.getCitizenById(1);
        assertThat(updated.getName()).isEqualTo("Aarav S.");
        assertThat(updated.getAddress()).isEqualTo("New Addr");
    }

    @Test
    void deleteCitizen_throwsNotFoundWhenMissing() {
        assertThatThrownBy(() -> citizenService.deleteCitizen(404))
                .isInstanceOf(NotFoundException.class);
    }
}
