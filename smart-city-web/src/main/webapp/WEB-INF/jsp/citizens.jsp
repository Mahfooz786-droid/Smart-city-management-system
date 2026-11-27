<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart City - Citizens</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="layout">
    <%@ include file="/WEB-INF/jsp/fragments/sidebar.jspf" %>
    <main>
        <div class="page-header">
            <div>
                <h1>Citizen Directory</h1>
                <p class="muted">Manage registered citizens, contact details, and records</p>
            </div>
            <button type="button" class="btn-primary" onclick="toggleDrawer('addForm')">+ Add Citizen</button>
        </div>

        <c:if test="${not empty success}">
            <div class="success-box"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="error-box"><c:out value="${error}"/></div>
        </c:if>

        <div class="kpi-grid">
            <div class="kpi-card">
                <div class="kpi-label">Registered Citizens</div>
                <div class="kpi-value">${fn:length(citizens)}</div>
            </div>
            <div class="kpi-card amber">
                <div class="kpi-label">Access Role</div>
                <div class="kpi-value" style="font-size:18px;padding-top:6px">Administrator</div>
            </div>
            <div class="kpi-card green">
                <div class="kpi-label">Password Policy</div>
                <div class="kpi-value" style="font-size:18px;padding-top:6px">BCrypt (Cost 12)</div>
            </div>
        </div>

        <div id="addForm" class="inline-drawer" style="display:none">
            <h3>Add a New Citizen</h3>
            <form method="post" action="${pageContext.request.contextPath}/citizens" class="grid-form">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="action" value="add">
                <label>Name<input type="text" name="name" required></label>
                <label>Email<input type="email" name="email" required></label>
                <label>Phone (10 digits)<input type="text" name="phone" pattern="\d{10}" required></label>
                <label>Password (min 6 chars)<input type="password" name="password" minlength="6" required></label>
                <label class="span2">Address<input type="text" name="address" required></label>
                <div class="span2 action-group">
                    <button type="submit" class="btn-primary">Save Citizen</button>
                    <button type="button" class="btn-secondary" onclick="toggleDrawer('addForm')">Cancel</button>
                </div>
            </form>
        </div>

        <div id="editForm" class="inline-drawer" style="display:none">
            <h3>Edit Citizen #<span id="edit-id-label"></span></h3>
            <form method="post" action="${pageContext.request.contextPath}/citizens" class="grid-form">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <input type="hidden" name="action" value="update">
                <input type="hidden" id="edit-id" name="citizenId">
                <label>Name<input id="edit-name" type="text" name="name" required></label>
                <label>Email<input id="edit-email" type="email" name="email" required></label>
                <label>Phone (10 digits)<input id="edit-phone" type="text" name="phone" pattern="\d{10}" required></label>
                <label>Address<input id="edit-address" type="text" name="address" required></label>
                <div class="span2 action-group">
                    <button type="submit" class="btn-primary">Update Citizen</button>
                    <button type="button" class="btn-secondary" onclick="document.getElementById('editForm').style.display='none'">Cancel</button>
                </div>
            </form>
        </div>

        <div class="card">
            <div class="card-row">
                <h2>All Citizens (${fn:length(citizens)})</h2>
                <input type="search" class="search-input" placeholder="Search name, email, or city..." oninput="filterTable(this.value, 'citizens-table')">
            </div>

            <div class="table-responsive">
                <table id="citizens-table">
                    <thead><tr>
                        <th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Address</th><th>Actions</th>
                    </tr></thead>
                    <tbody>
                    <c:forEach var="c" items="${citizens}">
                        <tr>
                            <td>#<c:out value="${c.id}"/></td>
                            <td><strong><c:out value="${c.name}"/></strong></td>
                            <td><c:out value="${c.email}"/></td>
                            <td><c:out value="${c.phone}"/></td>
                            <td><c:out value="${c.address}"/></td>
                            <td>
                                <div class="action-group">
                                    <button type="button" class="btn-secondary btn-sm"
                                            data-id="${c.id}"
                                            data-name="<c:out value='${c.name}'/>"
                                            data-email="<c:out value='${c.email}'/>"
                                            data-phone="<c:out value='${c.phone}'/>"
                                            data-address="<c:out value='${c.address}'/>"
                                            onclick="openEdit(this)">Edit</button>
                                    <form method="post" action="${pageContext.request.contextPath}/citizens"
                                          onsubmit="return confirm('Delete citizen #${c.id}? This also deletes their complaints and feedback.');">
                                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="citizenId" value="${c.id}">
                                        <button type="submit" class="btn-danger btn-sm">Delete</button>
                                    </form>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
<script>
function toggleDrawer(id) {
    var el = document.getElementById(id);
    el.style.display = el.style.display === 'none' ? '' : 'none';
}
function openEdit(btn) {
    document.getElementById('edit-id').value = btn.dataset.id;
    document.getElementById('edit-id-label').textContent = btn.dataset.id;
    document.getElementById('edit-name').value = btn.dataset.name;
    document.getElementById('edit-email').value = btn.dataset.email;
    document.getElementById('edit-phone').value = btn.dataset.phone;
    document.getElementById('edit-address').value = btn.dataset.address;
    document.getElementById('editForm').style.display = '';
    document.getElementById('editForm').scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}
function filterTable(q, tableId) {
    var term = q.toLowerCase();
    var rows = document.querySelectorAll('#' + tableId + ' tbody tr');
    rows.forEach(function(r) {
        r.style.display = r.textContent.toLowerCase().includes(term) ? '' : 'none';
    });
}
</script>
</body>
</html>
