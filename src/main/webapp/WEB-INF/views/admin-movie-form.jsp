<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Movie form | Movie Ticket Booking</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css"></head><body>
<%@ include file="fragments/header.jspf" %><main class="page-shell"><h1><c:choose><c:when test="${not empty movie}">Edit movie</c:when><c:otherwise>Add movie</c:otherwise></c:choose></h1>
<form class="card form-card" method="post" action="${pageContext.request.contextPath}/admin/movies/form">
<input type="hidden" name="_csrf" value="${csrfToken}"><c:if test="${not empty movie}"><input type="hidden" name="id" value="${movie.id}"></c:if>
<c:if test="${not empty errors.general}"><p class="field-error"><c:out value="${errors.general}" /></p></c:if>
<label class="form-field">Title<input name="title" required maxlength="200" value="<c:out value='${values.title != null ? values.title : movie.title}' />"><c:if test="${not empty errors.title}"><span class="field-error"><c:out value="${errors.title}" /></span></c:if></label>
<label class="form-field">Description<textarea name="description" maxlength="2000"><c:out value="${values.description != null ? values.description : movie.description}" /></textarea></label>
<label class="form-field">Duration (minutes)<input name="durationMinutes" type="number" min="1" max="400" required value="<c:out value='${values.durationMinutes != null ? values.durationMinutes : movie.durationMinutes}' />"><c:if test="${not empty errors.durationMinutes}"><span class="field-error"><c:out value="${errors.durationMinutes}" /></span></c:if></label>
<label class="form-field">Rating<input name="rating" maxlength="30" value="<c:out value='${values.rating != null ? values.rating : movie.rating}' />"></label>
<label class="form-field">Poster URL<input name="posterUrl" type="url" maxlength="1000" value="<c:out value='${values.posterUrl != null ? values.posterUrl : movie.posterUrl}' />"></label>
<div class="form-actions"><button type="submit">Save movie</button><a href="${pageContext.request.contextPath}/admin/movies">Cancel</a></div></form></main>
<%@ include file="fragments/footer.jspf" %></body></html>
