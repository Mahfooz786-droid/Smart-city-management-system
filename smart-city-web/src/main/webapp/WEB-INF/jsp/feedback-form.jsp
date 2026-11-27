<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Smart City - Give Feedback</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="layout">
    <%@ include file="/WEB-INF/jsp/fragments/sidebar.jspf" %>
    <main>
        <div class="page-header">
            <div>
                <h1>We Value Your Voice</h1>
                <p class="muted">Rate your experience with city services and share suggestions for improvement.</p>
            </div>
        </div>

        <c:if test="${not empty success}">
            <div class="success-box"><c:out value="${success}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="error-box"><c:out value="${error}"/></div>
        </c:if>

        <div class="card" style="max-width:720px">
            <h2>Submit Feedback</h2>
            <form method="post" action="${pageContext.request.contextPath}/feedback" class="grid-form">
                <input type="hidden" name="csrfToken" value="${csrfToken}">
                <label class="span2">Rating
                    <select name="rating" required>
                        <option value="5" selected>5 - Excellent</option>
                        <option value="4">4 - Very Good</option>
                        <option value="3">3 - Good</option>
                        <option value="2">2 - Fair</option>
                        <option value="1">1 - Poor</option>
                    </select>
                </label>
                <label class="span2">Comment
                    <textarea name="comment" rows="5" placeholder="Share your thoughts on municipal services..." required></textarea>
                </label>
                <div class="span2"><button type="submit" class="btn-primary">Submit Feedback</button></div>
            </form>
        </div>
    </main>
</div>
</body>
</html>
