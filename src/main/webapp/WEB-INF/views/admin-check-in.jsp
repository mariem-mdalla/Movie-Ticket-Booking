<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Check in | CINÉMA</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5"></head><body>
<%@ include file="fragments/header.jspf" %><main class="page-shell cinema-page admin-check-in-page">
<section class="cinema-hero cinema-hero--compact"><p class="eyebrow">Administration / Operations</p><h1>Check-in</h1><p class="page-intro">Look up a reservation using the confirmation code shown by the customer.</p></section>
<form class="card form-card admin-check-in-search" method="get" action="${pageContext.request.contextPath}/admin/check-in">
<label class="form-field">Confirmation code<input name="code" autocomplete="off" value="<c:out value='${param.code}' />" required></label>
<div class="form-actions"><button type="submit">Find reservation</button></div></form>
<c:if test="${not empty message}"><p class="notice-message admin-check-in-message" role="status"><c:out value="${message}" /></p></c:if>
<c:if test="${not empty param.code and notFound}"><section class="card error-card admin-check-in-result" role="status"><p class="eyebrow">NO MATCH</p><h2>Reservation not found</h2><p>Check the confirmation code and try again.</p></section></c:if>
<c:if test="${not empty reservation}"><section class="card admin-check-in-result" aria-labelledby="check-in-reservation-heading">
<div class="admin-check-in-result__heading"><div><p class="eyebrow">RESERVATION</p><h2 id="check-in-reservation-heading"><c:out value="${reservation.movieTitle}" /></h2></div><span class="reservation-status"><c:out value="${reservation.status}" /></span></div>
<p class="admin-check-in-code"><span>Confirmation code</span><strong><c:out value="${reservation.confirmationCode}" /></strong></p>
<dl class="reservation-facts admin-check-in-facts">
<div><dt>Customer</dt><dd><c:out value="${reservation.customerUsername}" /></dd></div>
<div><dt>Date</dt><dd><c:out value="${reservation.displayDate}" /></dd></div>
<div><dt>Time</dt><dd><c:out value="${reservation.displayStartTime}" />–<c:out value="${reservation.displayEndTime}" /></dd></div>
<div><dt>Room</dt><dd><c:out value="${reservation.auditoriumName}" /></dd></div>
<div><dt>Seats</dt><dd><c:forEach var="seat" items="${reservation.seatLabels}" varStatus="loop"><c:if test="${not loop.first}">, </c:if><c:out value="${seat}" /></c:forEach></dd></div>
</dl>
<c:if test="${reservation.checkInAllowed}"><form class="admin-check-in-action" method="post" action="${pageContext.request.contextPath}/admin/check-in">
<input type="hidden" name="_csrf" value="${csrfToken}"><input type="hidden" name="code" value="<c:out value='${reservation.confirmationCode}' />">
<button type="submit">Confirm check-in</button></form></c:if></section></c:if>
</main><%@ include file="fragments/footer.jspf" %></body></html>
