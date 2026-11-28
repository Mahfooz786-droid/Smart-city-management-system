<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart City - Citizen Registration</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="split">
    <div class="hero navy">
        <div class="brand coral">&#9679; SMART CITY</div>
        <h1>Join your city's<br>digital civic portal.</h1>
        <p>Create a verified citizen profile to file civic complaints, explore municipal
           departments, and share feedback on public services.</p>
    </div>
    <div class="form-panel">
        <h2>Create Citizen Account</h2>
        <h3>Fill in your details to register</h3>

        <c:if test="${not empty error}">
            <div class="error-box"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register" class="login-form">
            <input type="hidden" name="csrfToken" value="${csrfToken}"/>
            <div class="field">
                <label for="reg-name">Full Name</label>
                <input id="reg-name" type="text" name="name" value="<c:out value='${name}'/>" placeholder="e.g. Aarav Sharma" required>
            </div>
            <div class="field">
                <label for="reg-email">Email Address</label>
                <input id="reg-email" type="email" name="email" value="<c:out value='${email}'/>" placeholder="you@example.com" required>
            </div>
            <div class="field">
                <label for="reg-phone">10-Digit Mobile Number</label>
                <input id="reg-phone" type="text" name="phone" value="<c:out value='${phone}'/>" pattern="\d{10}" placeholder="9876543210" required>
            </div>
            <div class="field">
                <label for="reg-address">Residential Address</label>
                <input id="reg-address" type="text" name="address" value="<c:out value='${address}'/>" placeholder="House / Street / City" required>
            </div>
            <div class="field">
                <label for="reg-password">Password</label>
                <input id="reg-password" type="password" name="password" minlength="10"
                       placeholder="At least 10 characters" autocomplete="new-password" required>
                <p class="field-hint">Use 10+ characters with an uppercase letter, a lowercase letter,
                   a digit and a symbol. Common passwords are rejected.</p>
            </div>
            <button type="submit" class="btn-primary">Create Account</button>
            <p class="auth-alt">Already registered? <a href="${pageContext.request.contextPath}/login?role=citizen">Sign in here</a></p>
        </form>
    </div>
</div>
</body>
</html>
