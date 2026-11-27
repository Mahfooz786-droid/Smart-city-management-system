package com.smartcity.service;

import com.smartcity.concurrency.ComplaintProcessing;
import com.smartcity.concurrency.ComplaintProcessingExecutor;
import com.smartcity.exception.AuthorizationException;
import com.smartcity.exception.NotFoundException;
import com.smartcity.interfaces.ComplaintRepository;
import com.smartcity.model.Complaint;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Service-layer CRUD for {@link Complaint}.
 *
 * <p>Authorization rule: a citizen may only read / write their own
 * complaints. {@link #registerComplaint} and {@link #getComplaintsForCitizen}
 * enforce this by accepting the caller's citizenId and never trusting a
 * user-supplied citizenId for someone else's record.
 */
public class ComplaintService {

    private final ComplaintRepository complaints;

    public ComplaintService(ComplaintRepository complaints) {
        this.complaints = Objects.requireNonNull(complaints);
    }

    /**
     * Registers a new complaint on behalf of {@code citizenId}.
     *
     * @return the saved {@link Complaint} with id + status set
     */
    public Complaint registerComplaint(int citizenId, String subject, String description) {
        Validator.requirePositiveId(citizenId, "Citizen ID");
        Validator.requireNonBlank(subject, "Subject");
        Validator.requireNonBlank(description, "Description");

        Complaint c = new Complaint();
        c.setCitizenId(citizenId);
        c.setSubject(subject.trim());
        c.setDescription(description.trim());
        c.setStatus(Complaint.Status.PENDING);
        return complaints.save(c);
    }

    /**
     * Returns only the complaints that belong to the calling citizen.
     * Used by the citizen-facing dashboard.
     */
    public List<Complaint> getComplaintsForCitizen(int citizenId) {
        Validator.requirePositiveId(citizenId, "Citizen ID");
        return complaints.findByCitizenId(citizenId);
    }

    /**
     * Returns all complaints with the citizen name denormalised.
     * Used by the admin dashboard.
     */
    public List<Complaint> getAllComplaints() {
        return complaints.findAll();
    }

    /**
     * Updates the status of a complaint. Admin-only — caller must pass
     * {@code isAdmin = true} or the call is rejected.
     *
     * @throws AuthorizationException if the caller is not an admin
     * @throws NotFoundException       if no such complaint exists
     */
    public void updateStatus(int complaintId, Complaint.Status newStatus, boolean isAdmin) {
        if (!isAdmin) {
            throw new AuthorizationException("Only administrators may change complaint status.");
        }
        Validator.requirePositiveId(complaintId, "Complaint ID");
        complaints.updateStatus(complaintId, newStatus);
    }

    /**
     * Aggregates complaint counts by {@link Complaint.Status} using an {@link EnumMap}.
     * Guarantees every status key is present with a non-null count.
     */
    public Map<Complaint.Status, Long> summarizeByStatus(List<Complaint> list) {
        Map<Complaint.Status, Long> summary = new EnumMap<>(Complaint.Status.class);
        for (Complaint.Status s : Complaint.Status.values()) {
            summary.put(s, 0L);
        }
        if (list != null) {
            for (Complaint c : list) {
                if (c.getStatus() != null) {
                    summary.merge(c.getStatus(), 1L, Long::sum);
                }
            }
        }
        return summary;
    }

    /**
     * Dispatches all currently {@link Complaint.Status#PENDING} complaints through
     * the thread-safe {@link ComplaintProcessingExecutor} for parallel triage.
     *
     * @return the number of pending complaints processed
     */
    public int dispatchPendingTriage(ComplaintProcessingExecutor executor, boolean isAdmin) {
        if (!isAdmin) {
            throw new AuthorizationException("Only administrators may run batch complaint triage.");
        }
        Objects.requireNonNull(executor, "executor must not be null");
        List<ComplaintProcessing> tasks = new ArrayList<>();
        for (Complaint c : complaints.findAll()) {
            if (c.getStatus() == Complaint.Status.PENDING) {
                tasks.add(new ComplaintProcessing("#" + c.getId() + " - " + c.getSubject()));
            }
        }
        if (tasks.isEmpty()) {
            return 0;
        }
        try {
            executor.processAll(tasks, 10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return tasks.size();
    }
}
