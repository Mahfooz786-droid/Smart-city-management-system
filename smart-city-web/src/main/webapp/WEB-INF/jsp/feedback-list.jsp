<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart City - Feedback</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="layout">
    <%@ include file="/WEB-INF/jsp/fragments/sidebar.jspf" %>
    <main>
        <div class="page-header">
            <div>
                <h1>Citizen Feedback</h1>
                <p class="muted">Review ratings and comments submitted across municipal services</p>
            </div>
        </div>

        <div class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-label">Total Responses</div>
                <div class="kpi-value">${fn:length(feedbackList)}</div>
            </div>
            <div class="kpi-card amber">
                <div class="kpi-label">Average Rating</div>
                <div class="kpi-value"><c:out value="${averageRating}"/> / 5</div>
            </div>
        </div>

        <div class="card">
            <div class="card-row">
                <h2>All Feedback (${fn:length(feedbackList)})</h2>
                <input type="search" class="search-input" placeholder="Search citizen or comment..." oninput="filterFeedback(this.value)">
            </div>
            <div class="table-responsive">
                <table id="feedback-table">
                    <thead><tr>
                        <th>ID</th><th>Citizen</th><th>Rating</th><th>Comment</th><th>Submitted</th>
                    </tr></thead>
                    <tbody>
                    <c:forEach var="f" items="${feedbackList}">
                        <tr>
                            <td>#<c:out value="${f.id}"/></td>
                            <td><strong><c:out value="${f.citizenName}"/></strong></td>
                            <td><span class="rating-pill"><c:out value="${f.rating}"/>/5</span></td>
                            <td><c:out value="${f.comment}"/></td>
                            <td>${f.createdAt == null ? '' : f.createdAt.toLocalDate()}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
<script>
function filterFeedback(q) {
    var term = q.toLowerCase();
    document.querySelectorAll('#feedback-table tbody tr').forEach(function(r) {
        r.style.display = r.textContent.toLowerCase().includes(term) ? '' : 'none';
    });
}
</script>
</body>
</html>
