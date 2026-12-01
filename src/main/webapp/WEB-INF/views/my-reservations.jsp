<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My Reservations | Movie Ticket Booking</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell">
        <h1>My Reservations</h1>
        <p class="page-intro">Your recent bookings, newest first.</p>
        <c:choose>
            <c:when test="${empty reservations}">
                <section class="card"><p>You do not have any reservations yet.</p>
                    <a class="button" href="${pageContext.request.contextPath}/showtimes">Browse showtimes</a>
                </section>
            </c:when>
            <c:otherwise>
                <ul class="reservation-list">
                    <c:forEach var="reservation" items="${reservations}">
                        <li class="card">
                            <h2><c:out value="${reservation.movieTitle}" /></h2>
                            <p><c:out value="${reservation.displayDate}" /> ·
                                <c:out value="${reservation.displayStartTime}" />–<c:out value="${reservation.displayEndTime}" />
                                · <c:out value="${reservation.auditoriumName}" /></p>
                            <p>Seats: <c:forEach var="seat" items="${reservation.seatLabels}" varStatus="loop"><c:if test="${not loop.first}">, </c:if><c:out value="${seat}" /></c:forEach></p>
                            <p>Code: <strong><c:out value="${reservation.confirmationCode}" /></strong>
                                · Status: <c:out value="${reservation.status}" /></p>
                            <a class="button" href="${pageContext.request.contextPath}/reservation?code=${reservation.confirmationCode}">View confirmation</a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
