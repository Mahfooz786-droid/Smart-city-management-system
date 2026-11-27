package com.smartcity.dao;

import com.smartcity.exception.DatabaseException;
import com.smartcity.model.Citizen;
import com.smartcity.security.PasswordHasher;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcCitizenRepositoryTest extends AbstractDaoTest {

    @Test
    void saveAndFindById_roundTrip() {
        JdbcCitizenRepository repo = new JdbcCitizenRepository(db);
        Citizen saved = repo.save(new Citizen(0, "Neha Gupta", "neha@example.com",
                "9876543210", PasswordHasher.hash("secret12"), "10 Sector 5"));

        assertThat(saved.getId()).isPositive();
        Optional<Citizen> loaded = repo.findById(saved.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getName()).isEqualTo("Neha Gupta");
        assertThat(loaded.get().getEmail()).isEqualTo("neha@example.com");
    }

    @Test
    void findByEmail_returnsMatchingCitizen() {
        loadSeedData();
        JdbcCitizenRepository repo = new JdbcCitizenRepository(db);

        Optional<Citizen> aarav = repo.findByEmail("aarav@example.com");
        assertThat(aarav).isPresent();
        assertThat(aarav.get().getName()).isEqualTo("Aarav Sharma");
        assertThat(repo.findByEmail("missing@example.com")).isEmpty();
    }

    @Test
    void findAll_returnsAllPersistedRows() {
        loadSeedData();
        JdbcCitizenRepository repo = new JdbcCitizenRepository(db);

        List<Citizen> all = repo.findAll();
        assertThat(all).hasSize(5);
    }

    @Test
    void update_modifiesPersistedCitizenFields() {
        loadSeedData();
        JdbcCitizenRepository repo = new JdbcCitizenRepository(db);
        Citizen c = repo.findByEmail("aarav@example.com").orElseThrow();
        c.setAddress("99 Updated Avenue");
        c.setPhone("9000000001");
        repo.update(c);

        Citizen reloaded = repo.findById(c.getId()).orElseThrow();
        assertThat(reloaded.getAddress()).isEqualTo("99 Updated Avenue");
        assertThat(reloaded.getPhone()).isEqualTo("9000000001");
    }

    @Test
    void deleteById_cascadesToComplaintsAndFeedback() {
        loadSeedData();
        JdbcCitizenRepository citizenRepo = new JdbcCitizenRepository(db);
        JdbcComplaintRepository complaintRepo = new JdbcComplaintRepository(db);

        citizenRepo.deleteById(1);
        assertThat(citizenRepo.findById(1)).isEmpty();
        assertThat(complaintRepo.findByCitizenId(1)).isEmpty();
    }

    @Test
    void deleteById_throwsWhenMissing() {
        JdbcCitizenRepository repo = new JdbcCitizenRepository(db);
        assertThatThrownBy(() -> repo.deleteById(9999))
                .isInstanceOf(DatabaseException.class)
                .hasMessageContaining("9999");
    }
}
