<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Check in | Movie Ticket Booking</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css"></head><body>
<%@ include file="fragments/header.jspf" %><main class="page-shell"><h1>Check in by confirmation code</h1>
<p class="page-intro">Ask the customer to show the confirmation code from their reservation page or My Reservations list, then enter it below.</p>
<c:if test="${not empty message}"><p class="notice-message"><c:out value="${message}" /></p></c:if>
<form class="card form-card" method="get" action="${pageContext.request.contextPath}/admin/check-in">
<label class="form-field">Confirmation code<input name="code" value="<c:out value='${param.code}' />" required></label>
<div class="form-actions"><button type="submit">Find reservation</button></div></form>
<c:if test="${not empty param.code and notFound}"><section class="card error-card"><p class="error-message">Reservation not found.</p></section></c:if>
<c:if test="${not empty reservation}"><section class="card reservation-card">
<h2><c:out value="${reservation.movieTitle}" /></h2><p>Customer: <c:out value="${reservation.customerUsername}" /></p>
<p>Room: <c:out value="${reservation.auditoriumName}" /></p>
<p><c:out value="${reservation.displayDate}" /></p>
<p>Time: <c:out value="${reservation.displayStartTime}" /> – <c:out value="${reservation.displayEndTime}" /></p>
<p>Seats: <c:forEach var="seat" items="${reservation.seatLabels}" varStatus="loop"><c:if test="${not loop.first}">, </c:if><c:out value="${seat}" /></c:forEach></p>
<p>Status: <c:out value="${reservation.status}" /></p>
<c:if test="${reservation.checkInAllowed}"><form method="post" action="${pageContext.request.contextPath}/admin/check-in">
<input type="hidden" name="_csrf" value="${csrfToken}"><input type="hidden" name="code" value="<c:out value='${reservation.confirmationCode}' />">
<button type="submit">Check in</button></form></c:if></section></c:if>
</main><%@ include file="fragments/footer.jspf" %></body></html>
