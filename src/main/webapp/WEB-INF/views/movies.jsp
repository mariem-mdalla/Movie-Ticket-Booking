<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Movies | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell cinema-page">
        <section class="cinema-hero" aria-labelledby="catalog-title">
            <p class="eyebrow">The collection</p>
            <div class="cinema-hero__row">
                <div>
                    <h1 id="catalog-title">Our Movies</h1>
                    <p class="page-intro">Browse the films currently in our cinema catalog.</p>
                </div>
                <p class="cinema-count"><c:out value="${empty movies ? 0 : movies.size()}" /> films</p>
            </div>
        </section>

        <c:choose>
            <c:when test="${empty movies}">
                <section class="card cinema-empty"><p>No movies are available yet.</p></section>
            </c:when>
            <c:otherwise>
                <ul class="card-grid movie-collection">
                    <c:forEach var="movie" items="${movies}">
                        <li class="movie-card">
                            <c:if test="${not empty movie.posterUrl}">
                                <figure class="movie-card__poster">
                                    <c:choose>
                                        <c:when test="${fn:startsWith(movie.posterUrl, 'http://') or fn:startsWith(movie.posterUrl, 'https://')}"><img src="<c:out value='${movie.posterUrl}' />" alt="Poster for <c:out value='${movie.title}' />" loading="lazy"></c:when>
                                        <c:otherwise><img src="${pageContext.request.contextPath}<c:out value='${movie.posterUrl}' />" alt="Poster for <c:out value='${movie.title}' />" loading="lazy"></c:otherwise>
                                    </c:choose>
                                </figure>
                            </c:if>
                            <div class="movie-card__body">
                                <h2><c:out value="${movie.title}" /></h2>
                                <p class="movie-card__meta"><c:out value="${movie.durationMinutes}" /> min</p>
                                <c:if test="${not empty movie.description}">
                                    <p class="movie-card__description"><c:out value="${movie.description}" /></p>
                                </c:if>
                                <a class="button button--outline" href="${pageContext.request.contextPath}/showtimes?movieId=${movie.id}#programme">View programme <span aria-hidden="true">→</span></a>
                            </div>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
