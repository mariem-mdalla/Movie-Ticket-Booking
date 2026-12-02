<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Manage movies | CINÉMA</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5"></head><body>
<%@ include file="fragments/header.jspf" %><main class="page-shell cinema-page">
<section class="cinema-hero cinema-hero--compact"><p class="eyebrow">Administration / Movies</p><div class="cinema-hero__row"><div><h1>Manage Movies</h1><p class="page-intro">View and manage movies in your cinema catalog.</p></div><a class="button" href="${pageContext.request.contextPath}/admin/movies/form">＋ Add movie</a></div></section>
<c:if test="${param.updated eq '1'}"><p class="notice-message">Movie saved.</p></c:if>
<c:choose><c:when test="${empty movies}"><section class="card cinema-empty"><p>No movies are available.</p><a class="button" href="${pageContext.request.contextPath}/admin/movies/form">Add movie</a></section></c:when><c:otherwise>
<section class="admin-movie-list" aria-label="Movies in the catalog"><div class="admin-movie-list__head"><span>Title</span><span>Duration</span><span>Age classification</span><span></span></div>
<c:forEach var="movie" items="${movies}"><article class="admin-movie-row">
<div class="admin-movie-row__title"><c:if test="${not empty movie.posterUrl}"><c:choose>
<c:when test="${fn:startsWith(movie.posterUrl, 'http://') or fn:startsWith(movie.posterUrl, 'https://')}"><img src="<c:out value='${movie.posterUrl}' />" alt="" loading="lazy"></c:when>
<c:otherwise><img src="${pageContext.request.contextPath}<c:out value='${movie.posterUrl}' />" alt="" loading="lazy"></c:otherwise>
</c:choose></c:if><h2><c:out value="${movie.title}" /></h2></div>
<p><c:out value="${movie.durationMinutes}" /> min</p><p><c:out value="${empty movie.rating ? '—' : movie.rating}" /></p>
<a class="text-link" href="${pageContext.request.contextPath}/admin/movies/form?id=${movie.id}">Edit <span aria-hidden="true">↗</span></a>
</article></c:forEach></section><p class="cinema-count admin-movie-list__count"><c:out value="${movies.size()}" /> movies in catalog</p>
</c:otherwise></c:choose></main><%@ include file="fragments/footer.jspf" %></body></html>
