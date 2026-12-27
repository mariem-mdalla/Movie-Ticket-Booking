<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Access restricted | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell cinema-page">
        <section class="card error-card error-card--access">
            <p class="eyebrow">ACCESS RESTRICTED · 403</p>
            <h1>This page isn’t available for this account.</h1>
            <p class="error-message"><c:out value="${errorMessage}" default="You do not have permission to access this page." /></p>
            <a class="button" href="${pageContext.request.contextPath}${sessionScope.authRole eq 'ADMIN' ? '/admin' : '/showtimes'}">${sessionScope.authRole eq 'ADMIN' ? 'Return to dashboard' : 'Return to programme'}</a>
        </section>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
