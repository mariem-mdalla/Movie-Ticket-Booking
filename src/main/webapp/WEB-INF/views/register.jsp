<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Create account | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body class="auth-page auth-page--register">
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell auth-layout auth-layout--register">
        <section class="auth-story" aria-labelledby="auth-story-heading">
            <p class="eyebrow">A NEW CINÉMA ACCOUNT</p>
            <h1 id="auth-story-heading">The lights dim.<br>The story begins.</h1>
            <p class="auth-story__copy">Create an account to book seats and keep track of your reservations.</p>
            <figure class="auth-story__image">
                <img src="${pageContext.request.contextPath}/images/cinema-still.jpg" alt="Atmospheric cinema still beside the sea">
            </figure>
            <p class="auth-story__note">Browse a screening · Choose your seats · Keep your confirmation code</p>
        </section>

        <section class="auth-panel card" aria-labelledby="register-heading">
            <p class="eyebrow">CINÉMA — CUSTOMER ACCOUNT</p>
            <h2 id="register-heading">Create your account</h2>
            <p class="auth-panel__intro">Join CINÉMA to reserve seats and view your bookings.</p>
            <form class="auth-form" method="post" action="${pageContext.request.contextPath}/register">
                <input type="hidden" name="_csrf" value="${csrfToken}">
                <c:if test="${not empty returnTo}">
                    <input type="hidden" name="returnTo" value="${fn:escapeXml(returnTo)}">
                </c:if>
                <div class="form-field">
                    <label for="username">Username</label>
                    <input id="username" name="username" type="text" autocomplete="username"
                           minlength="3" maxlength="80" required value="${fn:escapeXml(usernameValue)}">
                    <span class="form-hint">Use 3–80 letters, numbers, dots, dashes, or underscores.</span>
                    <c:if test="${not empty errors.username}">
                        <span class="field-error"><c:out value="${errors.username}" /></span>
                    </c:if>
                </div>
                <div class="form-field">
                    <label for="password">Password</label>
                    <input id="password" name="password" type="password" autocomplete="new-password"
                           minlength="8" required>
                    <span class="form-hint">Use at least 8 characters.</span>
                    <c:if test="${not empty errors.password}">
                        <span class="field-error"><c:out value="${errors.password}" /></span>
                    </c:if>
                </div>
                <div class="form-field">
                    <label for="confirmPassword">Confirm password</label>
                    <input id="confirmPassword" name="confirmPassword" type="password"
                           autocomplete="new-password" minlength="8" required>
                    <c:if test="${not empty errors.confirmPassword}">
                        <span class="field-error"><c:out value="${errors.confirmPassword}" /></span>
                    </c:if>
                </div>
                <button class="button--wide" type="submit">Create account</button>
            </form>
            <p class="auth-switch">Already have an account? <a href="${pageContext.request.contextPath}/login<c:if test='${not empty returnTo}'>?returnTo=${fn:escapeXml(returnTo)}</c:if>">Sign in</a></p>
        </section>
    </main>
    <%@ include file="fragments/footer.jspf" %>
</body>
</html>
