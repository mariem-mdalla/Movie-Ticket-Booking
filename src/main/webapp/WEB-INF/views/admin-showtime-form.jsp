<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>New showtime | Movie Ticket Booking</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css"></head><body>
<%@ include file="fragments/header.jspf" %><main class="page-shell"><h1>Create showtime</h1>
<c:if test="${param.created eq '1'}"><p class="notice-message">Showtime created.</p></c:if>
<c:if test="${not empty errors.general}"><p class="field-error"><c:out value="${errors.general}" /></p></c:if>
<p class="notice-message">The end time is calculated from the movie duration. Scheduling overlap checks are not part of this milestone.</p>
<form class="card form-card" method="post" action="${pageContext.request.contextPath}/admin/showtimes/new"><input type="hidden" name="_csrf" value="${csrfToken}">
<label class="form-field">Movie<select name="movieId" required><option value="">Choose a movie</option><c:forEach var="movie" items="${movies}"><option value="${movie.id}" <c:if test="${values.movieId eq movie.id}">selected</c:if>><c:out value="${movie.title}" /></option></c:forEach></select><c:if test="${not empty errors.movieId}"><span class="field-error"><c:out value="${errors.movieId}" /></span></c:if></label>
<label class="form-field">Room<select name="auditoriumId" required><option value="">Choose a room</option><c:forEach var="room" items="${auditoriums}"><option value="${room.id}" <c:if test="${values.auditoriumId eq room.id}">selected</c:if>><c:out value="${room.name}" /></option></c:forEach></select><c:if test="${not empty errors.auditoriumId}"><span class="field-error"><c:out value="${errors.auditoriumId}" /></span></c:if></label>
<label class="form-field">Start time<input type="datetime-local" name="startTime" value="<c:out value='${values.startTime}' />" required><c:if test="${not empty errors.startTime}"><span class="field-error"><c:out value="${errors.startTime}" /></span></c:if></label>
<label class="form-field">Price per seat (maximum 100.00)<input type="number" name="price" min="0.01" max="100.00" step="0.01" value="<c:out value='${values.price}' />" required><c:if test="${not empty errors.price}"><span class="field-error"><c:out value="${errors.price}" /></span></c:if></label>
<div class="form-actions"><button type="submit">Create showtime</button><a href="${pageContext.request.contextPath}/admin">Cancel</a></div></form></main>
<%@ include file="fragments/footer.jspf" %></body></html>
