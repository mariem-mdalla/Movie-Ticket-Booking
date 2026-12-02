<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
<title>My Reservations | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell cinema-page">
        <section class="cinema-hero cinema-hero--compact"><p class="eyebrow">Customer area</p>
        <h1>My Reservations</h1>
        <p class="page-intro">Your cinema bookings, all in one place.</p></section>
        <c:choose>
            <c:when test="${empty reservations}">
                <section class="card"><p>You do not have any reservations yet.</p>
                    <a class="button" href="${pageContext.request.contextPath}/showtimes">Browse showtimes</a>
                </section>
            </c:when>
            <c:otherwise>
                <p class="cinema-count"><c:out value="${reservations.size()}" /> reservations · most recent first</p>
                <ul class="reservation-list reservation-list--cinema">
                    <c:forEach var="reservation" items="${reservations}">
                        <li class="reservation-entry">
                            <div class="reservation-entry__main"><p class="eyebrow">Confirmation <strong><c:out value="${reservation.confirmationCode}" /></strong></p>
                            <span class="reservation-status"><c:out value="${reservation.status}" /></span>
                            <h2><c:out value="${reservation.movieTitle}" /></h2>
                            <dl class="reservation-facts">
                                <div><dt>Date</dt><dd><c:out value="${reservation.displayDate}" /></dd></div>
                                <div><dt>Time</dt><dd><c:out value="${reservation.displayStartTime}" />–<c:out value="${reservation.displayEndTime}" /></dd></div>
                                <div><dt>Room</dt><dd><c:out value="${reservation.auditoriumName}" /></dd></div>
                                <div><dt>Seats</dt><dd><c:forEach var="seat" items="${reservation.seatLabels}" varStatus="loop"><c:if test="${not loop.first}">, </c:if><c:out value="${seat}" /></c:forEach></dd></div>
                                <div><dt>Total</dt><dd><c:out value="${reservation.totalPrice}" /> TND</dd></div>
                            </dl></div>
                            <a class="button button--outline" href="${pageContext.request.contextPath}/reservation?code=${reservation.confirmationCode}">View confirmation <span aria-hidden="true">→</span></a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
