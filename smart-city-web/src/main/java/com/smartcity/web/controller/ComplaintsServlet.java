package com.smartcity.web.controller;

import com.smartcity.exception.SmartCityException;
import com.smartcity.model.Complaint;
import com.smartcity.service.ComplaintService;
import com.smartcity.util.SessionUser;
import com.smartcity.web.util.CSRFUtil;
import com.smartcity.web.util.SessionUtil;
import com.smartcity.web.util.WebContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Complaints endpoints. Behaviour depends on the caller's role:
 *
 * <ul>
 *   <li>Admin GET  → list ALL complaints (supports optional ?status= filter)</li>
 *   <li>Citizen GET → list only the caller's complaints</li>
 *   <li>Citizen POST → register a new complaint on the caller's behalf
 *       (the citizenId is taken from the session, never from the form)</li>
 *   <li>Admin POST (action=triage) → runs background thread-pool triage on pending complaints</li>
 * </ul>
 *
 * <p>The "never trust a user-supplied citizenId" rule from the
 * authentication rubric is enforced here: even if a citizen tampers with
 * the form to submit a complaint on someone else's behalf, we ignore
 * their supplied citizenId and use the one from the session.
 */
public class ComplaintsServlet extends HttpServlet {

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        SessionUser user = SessionUtil.get(req);
        try {
            SessionUtil.moveFlashToRequest(req);
            ComplaintService svc = WebContext.services().complaintService();
            List<Complaint> all = user.isAdmin()
                    ? svc.getAllComplaints()
                    : svc.getComplaintsForCitizen(user.getId());

            Map<Complaint.Status, Long> summary = svc.summarizeByStatus(all);
            String statusFilter = param(req, "status");
            List<Complaint> filtered = all;
            if (!statusFilter.isEmpty()) {
                filtered = all.stream()
                        .filter(c -> c.getStatus().dbValue().equalsIgnoreCase(statusFilter))
                        .collect(Collectors.toList());
            }

            req.setAttribute("complaints", filtered);
            req.setAttribute("totalCount", all.size());
            req.setAttribute("pendingCount", summary.getOrDefault(Complaint.Status.PENDING, 0L));
            req.setAttribute("inProgressCount", summary.getOrDefault(Complaint.Status.IN_PROGRESS, 0L));
            req.setAttribute("resolvedCount", summary.getOrDefault(Complaint.Status.RESOLVED, 0L));
            req.setAttribute("statusFilter", statusFilter);
            req.setAttribute("user", user);
            req.setAttribute("activeNav", "complaints");
            req.setAttribute("csrfToken", CSRFUtil.issue(req));
            req.getRequestDispatcher("/WEB-INF/jsp/complaints.jsp").forward(req, resp);
        } catch (SmartCityException ex) {
            req.setAttribute("error", ex.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/error.jsp").forward(req, resp);
        }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        SessionUser user = SessionUtil.get(req);
        String action = param(req, "action");
        if ("triage".equals(action)) {
            if (!user.isAdmin()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "Only administrators may run batch complaint triage.");
                return;
            }
            try {
                int processed = WebContext.services().complaintService()
                        .dispatchPendingTriage(WebContext.triageExecutor(), true);
                SessionUtil.setFlashSuccess(req,
                        processed == 0
                                ? "No pending complaints in the queue."
                                : "Dispatched " + processed + " pending complaint(s) through the concurrent worker pool.");
            } catch (SmartCityException ex) {
                SessionUtil.setFlashError(req, ex.getMessage());
            }
            resp.sendRedirect(req.getContextPath() + "/complaints");
            return;
        }

        if (!user.isCitizen()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Only citizens may register complaints.");
            return;
        }
        String subject = param(req, "subject");
        String description = param(req, "description");
        try {
            WebContext.services().complaintService().registerComplaint(
                    user.getId(), subject, description);  // citizenId from SESSION, not form
            SessionUtil.setFlashSuccess(req, "Complaint registered successfully (Status: Pending).");
            resp.sendRedirect(req.getContextPath() + "/complaints");
        } catch (SmartCityException ex) {
            SessionUtil.setFlashError(req, ex.getMessage());
            resp.sendRedirect(req.getContextPath() + "/complaints");
        }
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
