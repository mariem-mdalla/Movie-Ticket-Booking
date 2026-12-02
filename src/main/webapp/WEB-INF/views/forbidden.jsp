<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>403 — Not allowed | Movie Ticket Booking</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell">
        <section class="card error-card">
            <h1>403 — Not allowed</h1>
            <p class="error-message"><c:out value="${errorMessage}" default="You do not have permission to access this page." /></p>
            <a class="button" href="${pageContext.request.contextPath}/showtimes">Return to showtimes</a>
        </section>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
