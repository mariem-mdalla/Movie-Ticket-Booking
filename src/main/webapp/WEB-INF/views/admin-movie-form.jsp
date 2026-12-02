<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Movie form | CINÉMA</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5"></head><body>
<%@ include file="fragments/header.jspf" %><main class="page-shell cinema-page">
<section class="cinema-hero cinema-hero--compact"><p class="eyebrow">Administration / Movies</p><h1><c:choose><c:when test="${not empty movie}">Edit Movie</c:when><c:otherwise>Add Movie</c:otherwise></c:choose></h1><p class="page-intro">Update the information stored for this movie.</p><a class="text-link" href="${pageContext.request.contextPath}/admin/movies">← Back to manage movies</a></section>
<form class="card form-card" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/admin/movies/form">
<input type="hidden" name="_csrf" value="${csrfToken}"><c:if test="${not empty movie}"><input type="hidden" name="id" value="${movie.id}"></c:if>
<c:if test="${not empty errors.general}"><p class="field-error"><c:out value="${errors.general}" /></p></c:if>
<div class="admin-movie-editor">
<aside class="poster-upload-column">
<p class="form-label">Movie poster</p>
<c:set var="currentPoster" value="${values.posterUrl != null ? values.posterUrl : movie.posterUrl}" />
<c:if test="${not empty currentPoster}"><div class="poster-upload-preview"><c:choose>
<c:when test="${fn:startsWith(currentPoster, 'http://') or fn:startsWith(currentPoster, 'https://')}"><img src="<c:out value='${currentPoster}' />" alt="Current movie poster"></c:when>
<c:otherwise><img src="${pageContext.request.contextPath}<c:out value='${currentPoster}' />" alt="Current movie poster"></c:otherwise>
</c:choose></div></c:if>
<label class="poster-upload" for="posterFile"><span aria-hidden="true">↑</span><strong>Upload poster</strong><small>JPG or PNG · Max 2 MB</small><input id="posterFile" name="posterFile" type="file" accept="image/jpeg,image/png"><c:if test="${not empty errors.posterFile}"><span class="field-error"><c:out value="${errors.posterFile}" /></span></c:if></label>
<p class="form-hint">Or paste an existing poster URL below.</p>
</aside>
<div class="admin-form-grid">
<label class="form-field">Title<input name="title" required maxlength="200" value="<c:out value='${values.title != null ? values.title : movie.title}' />"><c:if test="${not empty errors.title}"><span class="field-error"><c:out value="${errors.title}" /></span></c:if></label>
<label class="form-field">Synopsis<textarea name="description" maxlength="2000"><c:out value="${values.description != null ? values.description : movie.description}" /></textarea></label>
<label class="form-field">Duration (minutes)<input name="durationMinutes" type="number" min="1" max="400" required value="<c:out value='${values.durationMinutes != null ? values.durationMinutes : movie.durationMinutes}' />"><c:if test="${not empty errors.durationMinutes}"><span class="field-error"><c:out value="${errors.durationMinutes}" /></span></c:if></label>
<label class="form-field">Age classification<input name="rating" maxlength="30" placeholder="For example: PG, 12A, 15" value="<c:out value='${values.rating != null ? values.rating : movie.rating}' />"></label>
<label class="form-field admin-form-grid__wide">Poster URL<input name="posterUrl" type="text" inputmode="url" maxlength="1000" placeholder="https://…" value="<c:out value='${values.posterUrl != null ? values.posterUrl : movie.posterUrl}' />"><c:if test="${not empty errors.posterUrl}"><span class="field-error"><c:out value="${errors.posterUrl}" /></span></c:if></label>
</div>
<div class="form-actions"><button type="submit">Save movie</button><a href="${pageContext.request.contextPath}/admin/movies">Cancel</a></div></form></main>
<%@ include file="fragments/footer.jspf" %></body></html>
