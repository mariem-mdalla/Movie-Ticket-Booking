<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Admin | Movie Ticket Booking</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css"></head><body>
<%@ include file="fragments/header.jspf" %>
<main class="page-shell"><h1>Admin dashboard</h1><p>Choose an administration task.</p>
<section class="reservation-list">
 <article class="card"><h2>Movies</h2><p>Review and edit the movie catalog.</p><a class="button" href="${pageContext.request.contextPath}/admin/movies">Manage movies</a></article>
 <article class="card"><h2>Add a movie</h2><p>Enter a new movie in the catalog.</p><a class="button" href="${pageContext.request.contextPath}/admin/movies/form">Add movie</a></article>
 <article class="card"><h2>Create a showtime</h2><p>Schedule a movie in a room.</p><a class="button" href="${pageContext.request.contextPath}/admin/showtimes/new">New showtime</a></article>
 <article class="card"><h2>Check in</h2><p>Find a reservation using its confirmation code.</p><a class="button" href="${pageContext.request.contextPath}/admin/check-in">Check in by code</a></article>
</section></main>
<%@ include file="fragments/footer.jspf" %></body></html>
