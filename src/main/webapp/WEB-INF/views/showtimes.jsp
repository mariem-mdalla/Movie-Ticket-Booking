<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Programme | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell programme-page">
        <c:choose>
            <c:when test="${empty showtimes}">
                <section class="programme-spotlight programme-spotlight--text-only">
                    <div class="programme-spotlight__copy">
                        <p class="eyebrow">CINÉMA PROGRAMME</p>
                        <h1>Films for <c:out value="${selectedDate}" /></h1>
                        <p class="page-intro"><c:choose><c:when test="${not empty selectedMovie}">No showtimes for <c:out value="${selectedMovie.title}" /> on this date.</c:when><c:otherwise>There are no showtimes listed for this date.</c:otherwise></c:choose></p>
                        <c:if test="${not empty selectedMovie}"><a class="text-link" href="${pageContext.request.contextPath}/showtimes">View all films in the programme <span aria-hidden="true">→</span></a></c:if>
                    </div>
                </section>
                <form class="date-picker" method="get" action="${pageContext.request.contextPath}/showtimes">
                    <label for="date">Choose a date</label>
                    <input id="date" name="date" type="date" value="${selectedDate}" required>
                    <c:if test="${not empty selectedMovieId}"><input type="hidden" name="movieId" value="${selectedMovieId}"></c:if>
                    <button type="submit">View programme</button>
                </form>
            </c:when>
            <c:otherwise>
                <c:set var="featured" value="${showtimes[0]}" />
                <section class="programme-spotlight ${empty featured.posterUrl ? 'programme-spotlight--text-only' : 'programme-spotlight--with-poster'}">
                    <c:if test="${not empty featured.posterUrl}">
                        <figure class="programme-spotlight__poster">
                            <c:choose>
                                <c:when test="${fn:startsWith(featured.posterUrl, 'http://') or fn:startsWith(featured.posterUrl, 'https://')}"><img src="${fn:escapeXml(featured.posterUrl)}" alt="Poster for ${fn:escapeXml(featured.movieTitle)}"></c:when>
                                <c:otherwise><img src="${pageContext.request.contextPath}${fn:escapeXml(featured.posterUrl)}" alt="Poster for ${fn:escapeXml(featured.movieTitle)}"></c:otherwise>
                            </c:choose>
                        </figure>
                    </c:if>
                    <div class="programme-spotlight__copy">
                        <p class="eyebrow">ON THE PROGRAMME</p>
                        <h1><c:out value="${featured.movieTitle}" /></h1>
                        <p class="spotlight-meta"><c:out value="${featured.displayDuration}" /><c:if test="${not empty featured.ageClassification}"> <span aria-hidden="true">·</span> Age classification: <c:out value="${featured.ageClassification}" /></c:if> <span aria-hidden="true">·</span> <c:out value="${featured.auditoriumName}" /></p>
                        <c:if test="${not empty featured.movieDescription}">
                            <p class="spotlight-description"><c:out value="${featured.movieDescription}" /></p>
                        </c:if>
                        <p class="spotlight-showing">Screening on <c:out value="${featured.displayDate}" /> · <c:out value="${featured.displayStartTime}" />–<c:out value="${featured.displayEndTime}" /></p>
                        <a class="text-link" href="${pageContext.request.contextPath}/showtimes/seats?id=${featured.id}">Explore this screening <span aria-hidden="true">↓</span></a>
                    </div>
                </section>

                <section id="programme" class="programme-section" aria-labelledby="programme-heading">
                    <div class="programme-heading-row">
                        <div>
                            <p class="eyebrow">PROGRAMME</p>
                            <h2 id="programme-heading"><c:choose><c:when test="${not empty selectedMovie}"><c:out value="${selectedMovie.title}" /> screenings</c:when><c:otherwise>Showtimes</c:otherwise></c:choose></h2>
                            <p class="programme-date"><c:out value="${showtimes[0].displayDate}" /></p>
                        </div>
                        <form class="date-picker date-picker--compact" method="get" action="${pageContext.request.contextPath}/showtimes">
                            <label for="programme-date">Choose a date</label>
                            <input id="programme-date" name="date" type="date" value="${selectedDate}" required>
                            <c:if test="${not empty selectedMovieId}"><input type="hidden" name="movieId" value="${selectedMovieId}"></c:if>
                            <button type="submit">View</button>
                        </form>
                    </div>

                    <div class="showtime-table" role="list" aria-label="Showtimes for this date">
                        <div class="showtime-table__header" aria-hidden="true">
                            <span>Start – end</span><span>Film</span><span>Room</span><span>Price</span><span></span>
                        </div>
                        <c:forEach var="showtime" items="${showtimes}">
                            <article class="showtime-row" role="listitem">
                                <p class="showtime-row__time"><strong><c:out value="${showtime.displayStartTime}" /></strong><span>– <c:out value="${showtime.displayEndTime}" /></span></p>
                                <div class="showtime-row__film">
                                    <h3><c:out value="${showtime.movieTitle}" /></h3>
                                    <p><c:out value="${showtime.displayDuration}" /><c:if test="${not empty showtime.ageClassification}"> · Age classification: <c:out value="${showtime.ageClassification}" /></c:if></p>
                                </div>
                                <p class="showtime-row__room"><c:out value="${showtime.auditoriumName}" /></p>
                                <p class="showtime-row__price"><c:out value="${showtime.price}" /> TND</p>
                                <a class="button button--outline" href="${pageContext.request.contextPath}/showtimes/seats?id=${showtime.id}">Select seats</a>
                            </article>
                        </c:forEach>
                    </div>
                    <p class="programme-note">Times are shown in local time.</p>
                </section>
            </c:otherwise>
        </c:choose>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
