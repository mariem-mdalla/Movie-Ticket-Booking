<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Reservation confirmation | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell confirmation-page">
        <p class="eyebrow confirmation-eyebrow">YOUR BOOKING</p>
        <section class="ticket-card card" aria-labelledby="confirmation-heading">
            <header class="ticket-card__header">
                <p class="eyebrow">BOOKING COMPLETE</p>
                <span class="ticket-success-icon" aria-hidden="true">✓</span>
                <h1 id="confirmation-heading">Reservation confirmed</h1>
                <p>Your seats are reserved. Show this code to cinema staff.</p>
                <div class="confirmation-code">
                    <span>CONFIRMATION CODE</span>
                    <strong><c:out value="${reservation.confirmationCode}" /></strong>
                </div>
            </header>

            <div class="ticket-card__details">
                <div class="ticket-card__film">
                    <c:if test="${not empty reservation.posterUrl}"><div class="ticket-card__poster"><c:choose>
                        <c:when test="${fn:startsWith(reservation.posterUrl, 'http://') or fn:startsWith(reservation.posterUrl, 'https://')}"><img src="<c:out value='${reservation.posterUrl}' />" alt="Poster for <c:out value='${reservation.movieTitle}' />"></c:when>
                        <c:otherwise><img src="${pageContext.request.contextPath}<c:out value='${reservation.posterUrl}' />" alt="Poster for <c:out value='${reservation.movieTitle}' />"></c:otherwise>
                    </c:choose></div></c:if>
                    <p class="eyebrow">FILM</p>
                    <h2><c:out value="${reservation.movieTitle}" /></h2>
                    <p class="ticket-status"><c:out value="${reservation.displayDuration}" /></p>
                </div>
                <dl class="ticket-facts">
                    <div><dt>Date</dt><dd><c:out value="${reservation.displayDate}" /></dd></div>
                    <div><dt>Room</dt><dd><c:out value="${reservation.auditoriumName}" /></dd></div>
                    <div><dt>Start</dt><dd><c:out value="${reservation.displayStartTime}" /></dd></div>
                    <div><dt>End</dt><dd><c:out value="${reservation.displayEndTime}" /></dd></div>
                    <div class="ticket-facts__seats"><dt>Seats</dt><dd>
                        <c:forEach var="seatLabel" items="${reservation.seatLabels}" varStatus="loop">
                            <c:if test="${not loop.first}">, </c:if><c:out value="${seatLabel}" />
                        </c:forEach>
                    </dd></div>
                </dl>
            </div>

            <footer class="ticket-card__total">
                <span><c:out value="${reservation.seatCount}" /> <c:choose><c:when test="${reservation.seatCount eq 1}">ticket</c:when><c:otherwise>tickets</c:otherwise></c:choose> · <c:out value="${reservation.pricePerSeat}" /> TND / seat</span>
                <strong><c:out value="${reservation.totalPrice}" /> TND</strong>
            </footer>
        </section>

        <div class="confirmation-actions">
            <a class="button button--outline" href="${pageContext.request.contextPath}/showtimes">Back to programme</a>
            <c:if test="${sessionScope.authRole eq 'CUSTOMER'}">
                <a class="button" href="${pageContext.request.contextPath}/my/reservations">My reservations</a>
            </c:if>
            <c:if test="${sessionScope.authRole eq 'ADMIN'}">
                <a class="button" href="${pageContext.request.contextPath}/admin">Admin dashboard</a>
            </c:if>
        </div>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
