<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Admin | CINÉMA</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5"></head><body>
<%@ include file="fragments/header.jspf" %>
<main class="page-shell cinema-page">
 <section class="cinema-hero"><p class="eyebrow">Administration</p><h1>Dashboard</h1><p class="page-intro">Manage the cinema with the tools available to you.</p></section>
 <section class="card-grid admin-actions" aria-label="Administration tasks">
  <article class="card admin-action"><span class="admin-action__index">01</span><p class="eyebrow">Catalog</p><h2>Manage movies</h2><p>View and edit movies in the cinema catalog.</p><a class="button" href="${pageContext.request.contextPath}/admin/movies">Manage movies <span aria-hidden="true">→</span></a></article>
  <article class="card admin-action"><span class="admin-action__index">02</span><p class="eyebrow">Catalog</p><h2>Add a movie</h2><p>Add a title with its existing catalog details.</p><a class="button" href="${pageContext.request.contextPath}/admin/movies/form">Add movie <span aria-hidden="true">→</span></a></article>
  <article class="card admin-action"><span class="admin-action__index">03</span><p class="eyebrow">Programme</p><h2>Create a showtime</h2><p>Schedule a movie in an auditorium.</p><a class="button" href="${pageContext.request.contextPath}/admin/showtimes/new">New showtime <span aria-hidden="true">→</span></a></article>
  <article class="card admin-action"><span class="admin-action__index">04</span><p class="eyebrow">Operations</p><h2>Check in</h2><p>Find and check in a reservation by its confirmation code.</p><a class="button" href="${pageContext.request.contextPath}/admin/check-in">Check in <span aria-hidden="true">→</span></a></article>
 </section>
</main>
<%@ include file="fragments/footer.jspf" %></body></html>
