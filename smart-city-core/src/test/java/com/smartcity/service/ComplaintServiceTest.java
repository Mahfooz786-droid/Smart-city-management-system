package com.smartcity.service;

import com.smartcity.concurrency.ComplaintProcessing;
import com.smartcity.concurrency.ComplaintProcessingExecutor;
import com.smartcity.dao.AbstractDaoTest;
import com.smartcity.exception.AuthorizationException;
import com.smartcity.exception.ValidationException;
import com.smartcity.model.Complaint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ComplaintServiceTest extends AbstractDaoTest {

    private ComplaintService complaintService;

    @BeforeEach
    void setUp() {
        loadSeedData();
        complaintService = new ServiceFactory(db).complaintService();
    }

    @Test
    void registerComplaint_persistsPendingComplaint() {
        Complaint c = complaintService.registerComplaint(1, "Pipe burst", "Main road valve leaking");
        assertThat(c.getId()).isPositive();
        assertThat(c.getStatus()).isEqualTo(Complaint.Status.PENDING);
    }

    @Test
    void registerComplaint_rejectsBlankSubject() {
        assertThatThrownBy(() -> complaintService.registerComplaint(1, "   ", "Valid description"))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Subject");
    }

    @Test
    void getComplaintsForCitizen_returnsOnlyCallerComplaints() {
        List<Complaint> list = complaintService.getComplaintsForCitizen(1);
        assertThat(list).hasSize(2);
    }

    @Test
    void updateStatus_requiresAdmin() {
        assertThatThrownBy(() -> complaintService.updateStatus(1, Complaint.Status.RESOLVED, false))
                .isInstanceOf(AuthorizationException.class);

        complaintService.updateStatus(1, Complaint.Status.IN_PROGRESS, true);
        Complaint reloaded = complaintService.getComplaintsForCitizen(1).stream()
                .filter(c -> c.getId() == 1)
                .findFirst().orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(Complaint.Status.IN_PROGRESS);
    }

    @Test
    void summarizeByStatusAndDispatchPendingTriage_workCorrectly() {
        List<Complaint> all = complaintService.getAllComplaints();
        Map<Complaint.Status, Long> summary = complaintService.summarizeByStatus(all);
        assertThat(summary.get(Complaint.Status.PENDING)).isEqualTo(3L);
        assertThat(summary.get(Complaint.Status.IN_PROGRESS)).isEqualTo(1L);
        assertThat(summary.get(Complaint.Status.RESOLVED)).isEqualTo(1L);

        ComplaintProcessing.resetCount();
        try (ComplaintProcessingExecutor exec = new ComplaintProcessingExecutor(2)) {
            int processed = complaintService.dispatchPendingTriage(exec, true);
            assertThat(processed).isEqualTo(3);
            assertThat(ComplaintProcessing.getComplaintCount()).isEqualTo(3);
        }
    }
}
