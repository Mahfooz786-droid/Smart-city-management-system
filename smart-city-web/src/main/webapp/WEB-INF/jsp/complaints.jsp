<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart City - Complaints</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="layout">
    <%@ include file="/WEB-INF/jsp/fragments/sidebar.jspf" %>
    <main>
        <div class="page-header">
            <div>
                <h1>${user.admin ? 'All Complaints' : 'My Complaints'}</h1>
                <p class="muted">
                    <c:choose>
                        <c:when test="${user.admin}">Monitor citizen grievances, triage pending items, and update resolution status.</c:when>
                        <c:otherwise>Register a new grievance or track the live status of your submitted complaints.</c:otherwise>
                    </c:choose>
                </p>
            </div>
            <c:if test="${user.admin}">
                <form method="post" action="${pageContext.request.contextPath}/complaints" style="margin:0">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <input type="hidden" name="action" value="triage">
                    <button type="submit" class="btn-primary">Run Batch Triage Queue</button>
                </form>
            </c:if>
        </div>

        <c:if test="${not empty success}">
            <div class="success-box"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="error-box"><c:out value="${error}"/></div>
        </c:if>

        <div class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-label">Total</div>
                <div class="kpi-value">${totalCount}</div>
            </div>
            <div class="kpi-card amber">
                <div class="kpi-label">Pending</div>
                <div class="kpi-value">${pendingCount}</div>
            </div>
            <div class="kpi-card">
                <div class="kpi-label">In Progress</div>
                <div class="kpi-value">${inProgressCount}</div>
            </div>
            <div class="kpi-card green">
                <div class="kpi-label">Resolved</div>
                <div class="kpi-value">${resolvedCount}</div>
            </div>
        </div>

        <c:if test="${not user.admin}">
            <div class="card">
                <h2>Register a New Complaint</h2>
                <form method="post" action="${pageContext.request.contextPath}/complaints" class="grid-form">
                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                    <label class="span2">Subject<input type="text" name="subject" placeholder="Short summary of the issue" required></label>
                    <label class="span2">Description<textarea name="description" rows="4" placeholder="Provide location and details..." required></textarea></label>
                    <div class="span2"><button type="submit" class="btn-primary">Register Complaint</button></div>
                </form>
            </div>
        </c:if>

        <div class="card">
            <div class="card-row">
                <h2>${user.admin ? 'All' : 'My'} Complaints (${fn:length(complaints)})</h2>
                <div class="toolbar">
                    <div class="filter-chips">
                        <a href="${pageContext.request.contextPath}/complaints" class="chip ${empty statusFilter ? 'active' : ''}">All</a>
                        <a href="${pageContext.request.contextPath}/complaints?status=Pending" class="chip ${statusFilter == 'Pending' ? 'active' : ''}">Pending</a>
                        <a href="${pageContext.request.contextPath}/complaints?status=In+Progress" class="chip ${statusFilter == 'In Progress' ? 'active' : ''}">In Progress</a>
                        <a href="${pageContext.request.contextPath}/complaints?status=Resolved" class="chip ${statusFilter == 'Resolved' ? 'active' : ''}">Resolved</a>
                    </div>
                    <input type="search" class="search-input" placeholder="Search subject or details..." oninput="filterComplaints(this.value)">
                </div>
            </div>
            <div class="table-responsive">
                <table id="complaints-table">
                    <thead><tr>
                        <th>ID</th>
                        <c:if test="${user.admin}"><th>Citizen</th></c:if>
                        <th>Subject</th>
                        <th>Description</th>
                        <th>Status</th>
                        <c:if test="${user.admin}"><th>Action</th></c:if>
                        <c:if test="${not user.admin}"><th>Filed</th></c:if>
                    </tr></thead>
                    <tbody>
                    <c:forEach var="c" items="${complaints}">
                        <tr>
                            <td>#<c:out value="${c.id}"/></td>
                            <c:if test="${user.admin}"><td><strong><c:out value="${c.citizenName}"/></strong></td></c:if>
                            <td><c:out value="${c.subject}"/></td>
                            <td><c:out value="${c.description}"/></td>
                            <td><span class="status-pill ${fn:replace(c.status.dbValue, ' ', '-')}"><c:out value="${c.status.dbValue}"/></span></td>
                            <c:if test="${user.admin}">
                                <td>
                                    <form method="post" action="${pageContext.request.contextPath}/complaints/status">
                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                        <input type="hidden" name="complaintId" value="${c.id}">
                                        <select name="status">
                                            <option value="Pending" ${c.status.dbValue == 'Pending' ? 'selected' : ''}>Pending</option>
                                            <option value="In Progress" ${c.status.dbValue == 'In Progress' ? 'selected' : ''}>In Progress</option>
                                            <option value="Resolved" ${c.status.dbValue == 'Resolved' ? 'selected' : ''}>Resolved</option>
                                        </select>
                                        <button type="submit" class="btn-secondary btn-sm">Update</button>
                                    </form>
                                </td>
                            </c:if>
                            <c:if test="${not user.admin}">
                                <td>${c.createdAt == null ? '' : c.createdAt.toLocalDate()}</td>
                            </c:if>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
<script>
function filterComplaints(q) {
    var term = q.toLowerCase();
    document.querySelectorAll('#complaints-table tbody tr').forEach(function(r) {
        r.style.display = r.textContent.toLowerCase().includes(term) ? '' : 'none';
    });
}
</script>
</body>
</html>
