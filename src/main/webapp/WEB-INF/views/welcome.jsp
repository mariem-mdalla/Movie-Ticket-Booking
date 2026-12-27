<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Welcome | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell cinema-page">
        <section class="cinema-hero cinema-hero--compact">
            <p class="eyebrow">WELCOME TO CINÉMA</p>
            <h1>Stories on the big screen.</h1>
            <p class="page-intro">Explore the films in our collection and find a screening time.</p>
            <a class="button" href="${pageContext.request.contextPath}/showtimes">Browse today’s programme</a>
        </section>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
