<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>New showtime | CINÉMA</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5"></head><body>
<%@ include file="fragments/header.jspf" %><main class="page-shell cinema-page admin-showtime-page">
<section class="cinema-hero cinema-hero--compact"><p class="eyebrow">Administration / Programme</p><h1>Create showtime</h1><p class="page-intro">Choose a film, room, and start time. The finish time is calculated from the film duration.</p><a class="text-link" href="${pageContext.request.contextPath}/admin">← Back to dashboard</a></section>
<c:if test="${param.created eq '1'}"><p class="notice-message">Showtime created.</p></c:if>
<c:if test="${not empty errors.general}"><p class="field-error"><c:out value="${errors.general}" /></p></c:if>
<form id="showtime-form" class="card form-card admin-showtime-form" method="post" action="${pageContext.request.contextPath}/admin/showtimes/new" data-turnaround-minutes="${turnaroundMinutes}"><input type="hidden" name="_csrf" value="${csrfToken}">
<div class="admin-form-grid">
<label class="form-field">Movie<select id="showtime-movie" name="movieId" required><option value="">Choose a movie</option><c:forEach var="movie" items="${movies}"><option value="${movie.id}" data-duration="${movie.durationMinutes}" <c:if test="${values.movieId eq movie.id}">selected</c:if>><c:out value="${movie.title}" /> · <c:out value="${movie.durationMinutes}" /> min</option></c:forEach></select><c:if test="${not empty errors.movieId}"><span class="field-error"><c:out value="${errors.movieId}" /></span></c:if></label>
<label class="form-field">Room<select name="auditoriumId" required><option value="">Choose a room</option><c:forEach var="room" items="${auditoriums}"><option value="${room.id}" <c:if test="${values.auditoriumId eq room.id}">selected</c:if>><c:out value="${room.name}" /></option></c:forEach></select><c:if test="${not empty errors.auditoriumId}"><span class="field-error"><c:out value="${errors.auditoriumId}" /></span></c:if></label>
<label class="form-field admin-form-grid__wide">Start time<input id="showtime-start" type="datetime-local" name="startTime" value="<c:out value='${values.startTime}' />" required><c:if test="${not empty errors.startTime}"><span class="field-error"><c:out value="${errors.startTime}" /></span></c:if></label>
<label class="form-field admin-form-grid__wide">Price per seat in TND (maximum 100.00)<input type="number" name="price" min="0.01" max="100.00" step="0.01" value="<c:out value='${values.price}' />" required><c:if test="${not empty errors.price}"><span class="field-error"><c:out value="${errors.price}" /></span></c:if></label>
</div>
<section class="showtime-preview" aria-live="polite"><p class="eyebrow">SCREENING TIME</p><p id="showtime-preview-text">Choose a film and start time to see when it ends.</p><p class="form-hint">Leave at least <c:out value="${turnaroundMinutes}" /> minutes after the film before scheduling the next screening in this room.</p></section>
<div class="form-actions"><button type="submit">Create showtime</button><a href="${pageContext.request.contextPath}/admin">Cancel</a></div></form></main>
<%@ include file="fragments/footer.jspf" %><script src="${pageContext.request.contextPath}/admin-showtime.js?v=turnaround-1" defer></script></body></html>
