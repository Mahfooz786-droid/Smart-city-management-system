package com.smartcity.dao;

import com.smartcity.exception.DatabaseException;
import com.smartcity.model.Complaint;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcComplaintRepositoryTest extends AbstractDaoTest {

    @Test
    void save_defaultsStatusToPendingAndGeneratesId() {
        loadSeedData();
        JdbcComplaintRepository repo = new JdbcComplaintRepository(db);
        Complaint c = new Complaint();
        c.setCitizenId(1);
        c.setSubject("Broken traffic signal");
        c.setDescription("Signal at Sector 18 junction is blinking amber.");

        Complaint saved = repo.save(c);
        assertThat(saved.getId()).isPositive();
        assertThat(saved.getStatus()).isEqualTo(Complaint.Status.PENDING);
    }

    @Test
    void findByCitizenId_returnsOnlyThisCitizenComplaints() {
        loadSeedData();
        JdbcComplaintRepository repo = new JdbcComplaintRepository(db);

        List<Complaint> aaravComplaints = repo.findByCitizenId(1);
        assertThat(aaravComplaints).hasSize(2)
                .allMatch(c -> c.getCitizenId() == 1);
    }

    @Test
    void findAll_denormalisesCitizenName() {
        loadSeedData();
        JdbcComplaintRepository repo = new JdbcComplaintRepository(db);

        List<Complaint> all = repo.findAll();
        assertThat(all).hasSize(5)
                .allMatch(c -> c.getCitizenName() != null && !c.getCitizenName().isBlank());
    }

    @Test
    void updateStatus_changesStatusInDatabase() {
        loadSeedData();
        JdbcComplaintRepository repo = new JdbcComplaintRepository(db);
        repo.updateStatus(1, Complaint.Status.RESOLVED);

        Complaint updated = repo.findByCitizenId(1).stream()
                .filter(c -> c.getId() == 1)
                .findFirst().orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(Complaint.Status.RESOLVED);
    }

    @Test
    void updateStatus_throwsWhenComplaintMissing() {
        JdbcComplaintRepository repo = new JdbcComplaintRepository(db);
        assertThatThrownBy(() -> repo.updateStatus(9999, Complaint.Status.IN_PROGRESS))
                .isInstanceOf(DatabaseException.class)
                .hasMessageContaining("9999");
    }
}
