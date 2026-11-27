<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart City - Error</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="error-page">
    <h1>Something went wrong</h1>
    <div class="error-box"><c:out value="${error}"/></div>
    <c:choose>
        <c:when test="${not empty sessionScope['smartcity.user']}">
            <a href="${pageContext.request.contextPath}/complaints" class="btn-primary">Return to Dashboard</a>
        </c:when>
        <c:otherwise>
            <a href="${pageContext.request.contextPath}/login" class="btn-primary">Back to Login</a>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
