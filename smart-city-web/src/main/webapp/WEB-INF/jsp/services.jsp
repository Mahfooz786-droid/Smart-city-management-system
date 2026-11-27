<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart City - City Services</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="layout">
    <%@ include file="/WEB-INF/jsp/fragments/sidebar.jspf" %>
    <main>
        <div class="page-header">
            <div>
                <h1>City Services</h1>
                <p class="muted">Municipal services and live departmental availability</p>
            </div>
            <input type="search" class="search-input" placeholder="Filter services or department..." oninput="filterServices(this.value)">
        </div>

        <div class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-label">Total Services</div>
                <div class="kpi-value">${fn:length(services)}</div>
            </div>
            <div class="kpi-card green">
                <div class="kpi-label">Active</div>
                <div class="kpi-value">${activeCount}</div>
            </div>
            <div class="kpi-card amber">
                <div class="kpi-label">Maintenance / Other</div>
                <div class="kpi-value">${maintenanceCount}</div>
            </div>
        </div>

        <div class="services-grid" id="services-grid">
            <c:forEach var="s" items="${services}">
                <div class="service-card">
                    <div class="service-name"><c:out value="${s.name}"/></div>
                    <div class="service-dept"><c:out value="${s.department}"/></div>
                    <div class="service-desc"><c:out value="${s.description}"/></div>
                    <div class="service-status status-${s.status.dbValue}"><c:out value="${s.status.dbValue}"/></div>
                </div>
            </c:forEach>
        </div>
    </main>
</div>
<script>
function filterServices(q) {
    var term = q.toLowerCase();
    document.querySelectorAll('#services-grid .service-card').forEach(function(card) {
        card.style.display = card.textContent.toLowerCase().includes(term) ? '' : 'none';
    });
}
</script>
</body>
</html>
