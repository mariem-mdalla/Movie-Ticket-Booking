<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Register | Movie Ticket Booking</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell">
        <h1>Create your account</h1>
        <p class="page-intro">Register as a customer to reserve seats and keep track of your bookings.</p>
        <form class="card form-card" method="post" action="${pageContext.request.contextPath}/register">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <c:if test="${not empty returnTo}">
                <input type="hidden" name="returnTo" value="${fn:escapeXml(returnTo)}">
            </c:if>
            <div class="form-field">
                <label for="username">Username</label>
                <input id="username" name="username" type="text" autocomplete="username"
                       minlength="3" maxlength="80" required value="${fn:escapeXml(usernameValue)}">
                <c:if test="${not empty errors.username}"><span class="field-error"><c:out value="${errors.username}" /></span></c:if>
            </div>
            <div class="form-field">
                <label for="password">Password</label>
                <input id="password" name="password" type="password" autocomplete="new-password"
                       minlength="8" required>
                <c:if test="${not empty errors.password}"><span class="field-error"><c:out value="${errors.password}" /></span></c:if>
            </div>
            <div class="form-field">
                <label for="confirmPassword">Confirm password</label>
                <input id="confirmPassword" name="confirmPassword" type="password"
                       autocomplete="new-password" minlength="8" required>
                <c:if test="${not empty errors.confirmPassword}"><span class="field-error"><c:out value="${errors.confirmPassword}" /></span></c:if>
            </div>
            <div class="form-actions">
                <button type="submit">Create account</button>
                <a href="${pageContext.request.contextPath}/login">I already have an account</a>
            </div>
        </form>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
