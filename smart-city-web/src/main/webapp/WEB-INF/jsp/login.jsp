<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart City - Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="split">
    <div class="hero navy">
        <div class="brand teal">&#9679; SMART CITY</div>
        <h1>Empowering citizens.<br>Connecting services.<br>Building smarter cities.</h1>
        <p>A centralised platform for citizens, municipal services, and city administrators.
           Log in to register grievances, track resolution progress, and review public services.</p>
        <div class="hero-stats">
            <div class="hero-stat"><strong>24/7</strong><span>Portal Access</span></div>
            <div class="hero-stat"><strong>6+</strong><span>Municipal Services</span></div>
            <div class="hero-stat"><strong>BCrypt</strong><span>Protected Auth</span></div>
        </div>
    </div>
    <div class="form-panel">
        <h2>Welcome back</h2>
        <h3>Sign in to your Smart City account</h3>

        <c:if test="${not empty success}">
            <div class="success-box"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="error-box"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" class="login-form">
            <input type="hidden" name="csrfToken" value="${csrfToken}"/>

            <div class="role-toggle">
                <label id="lbl-admin" class="${selectedRole == 'citizen' ? '' : 'selected'}">
                    <input type="radio" name="role" value="admin" ${selectedRole == 'citizen' ? '' : 'checked'} onchange="updateRole()"> Administrator
                </label>
                <label id="lbl-citizen" class="${selectedRole == 'citizen' ? 'selected' : ''}">
                    <input type="radio" name="role" value="citizen" ${selectedRole == 'citizen' ? 'checked' : ''} onchange="updateRole()"> Citizen
                </label>
            </div>

            <div id="admin-fields" class="field">
                <label for="username-input">Username</label>
                <input id="username-input" type="text" name="username" placeholder="admin" autocomplete="username">
            </div>

            <div id="citizen-fields" class="field" style="display:none">
                <label for="email-input">Email Address</label>
                <input id="email-input" type="email" name="email" placeholder="you@example.com" autocomplete="email">
            </div>

            <div class="field">
                <label for="password-input">Password</label>
                <input id="password-input" type="password" name="password" placeholder="Your password" autocomplete="current-password" required>
            </div>

            <button type="submit" class="btn-primary">Sign In</button>
            <p class="hint">Citizens sign in with the account they registered. Administrators use the
               account provisioned by <code>ADMIN_USERNAME</code> / <code>ADMIN_INITIAL_PASSWORD</code> on first run.</p>
            <p class="auth-alt">New citizen? <a href="${pageContext.request.contextPath}/register">Create a citizen account</a></p>
        </form>
    </div>
</div>
<script>
function updateRole() {
    var role = document.querySelector('input[name=role]:checked').value;
    var isAdmin = (role === 'admin');
    var adminBox = document.getElementById('admin-fields');
    var citizenBox = document.getElementById('citizen-fields');
    var usernameInput = document.getElementById('username-input');
    var emailInput = document.getElementById('email-input');

    adminBox.style.display = isAdmin ? 'flex' : 'none';
    citizenBox.style.display = isAdmin ? 'none' : 'flex';

    usernameInput.disabled = !isAdmin;
    usernameInput.required = isAdmin;
    emailInput.disabled = isAdmin;
    emailInput.required = !isAdmin;

    document.getElementById('lbl-admin').classList.toggle('selected', isAdmin);
    document.getElementById('lbl-citizen').classList.toggle('selected', !isAdmin);
    document.getElementById('password-input').placeholder = isAdmin ? 'Administrator password' : 'Your password';
}
updateRole();
</script>
</body>
</html>
