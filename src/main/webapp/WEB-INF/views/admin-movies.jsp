<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Manage movies | Movie Ticket Booking</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css"></head><body>
<%@ include file="fragments/header.jspf" %><main class="page-shell"><h1>Manage movies</h1>
<c:if test="${param.updated eq '1'}"><p class="notice-message">Movie saved.</p></c:if>
<p><a class="button" href="${pageContext.request.contextPath}/admin/movies/form">Add movie</a></p>
<c:choose><c:when test="${empty movies}"><p>No movies are available.</p></c:when><c:otherwise><ul class="reservation-list">
<c:forEach var="movie" items="${movies}"><li class="card"><h2><c:out value="${movie.title}" /></h2>
<p><c:out value="${movie.durationMinutes}" /> minutes<c:if test="${not empty movie.rating}"> · <c:out value="${movie.rating}" /></c:if></p>
<a class="button" href="${pageContext.request.contextPath}/admin/movies/form?id=${movie.id}">Edit</a></li></c:forEach>
</ul></c:otherwise></c:choose></main><%@ include file="fragments/footer.jspf" %></body></html>
