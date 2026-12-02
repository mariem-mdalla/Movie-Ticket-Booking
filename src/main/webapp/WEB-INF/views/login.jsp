<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Log in | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body class="auth-page auth-page--login">
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell auth-layout">
        <section class="auth-story" aria-labelledby="auth-story-heading">
            <p class="eyebrow">YOUR CINÉMA ACCOUNT</p>
            <h1 id="auth-story-heading">The lights dim.<br>The story begins.</h1>
            <p class="auth-story__copy">Sign in to choose seats and keep track of your reservations.</p>
            <figure class="auth-story__image">
                <img src="${pageContext.request.contextPath}/images/cinema-still.jpg" alt="Atmospheric cinema still beside the sea">
            </figure>
            <p class="auth-story__note">Browse a screening · Choose your seats · Keep your confirmation code</p>
        </section>

        <section class="auth-panel card" aria-labelledby="login-heading">
            <p class="eyebrow">CINÉMA — CUSTOMER LOGIN</p>
            <h2 id="login-heading">Welcome back</h2>
            <p class="auth-panel__intro">Sign in to continue to your bookings.</p>
            <c:if test="${not empty notice}">
                <p class="notice-message" role="status"><c:out value="${notice}" /></p>
            </c:if>
            <form class="auth-form" method="post" action="${pageContext.request.contextPath}/login">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <c:if test="${not empty returnTo}">
                    <input type="hidden" name="returnTo" value="${fn:escapeXml(returnTo)}">
                </c:if>
                <c:if test="${not empty loginReason}">
                    <input type="hidden" name="reason" value="${loginReason}">
                </c:if>
                <div class="form-field">
                    <label for="username">Username</label>
                    <input id="username" name="username" type="text" autocomplete="username" required
                           value="${fn:escapeXml(usernameValue)}">
                    <c:if test="${not empty errors.username}">
                        <span class="field-error"><c:out value="${errors.username}" /></span>
                    </c:if>
                </div>
                <div class="form-field">
                    <label for="password">Password</label>
                    <input id="password" name="password" type="password" autocomplete="current-password" required>
                    <c:if test="${not empty errors.password}">
                        <span class="field-error"><c:out value="${errors.password}" /></span>
                    </c:if>
                </div>
                <button class="button--wide" type="submit">Sign in</button>
            </form>
            <p class="auth-switch">Don't have an account? <a href="${pageContext.request.contextPath}/register<c:if test='${not empty returnTo}'>?returnTo=${fn:escapeXml(returnTo)}</c:if>">Create an account</a></p>
        </section>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
