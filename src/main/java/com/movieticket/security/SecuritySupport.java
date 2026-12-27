package com.movieticket.security;

import com.movieticket.entity.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.UUID;

public final class SecuritySupport {

    public static final String USER_ID = "authUserId";
    public static final String USERNAME = "authUsername";
    public static final String ROLE = "authRole";
    public static final String CSRF_TOKEN = "csrfToken";
    public static final String CSRF_PARAMETER = "_csrf";
    public static final String PENDING_BOOKING_SHOWTIME_ID = "pendingBookingShowtimeId";
    public static final String PENDING_BOOKING_SEAT_IDS = "pendingBookingSeatIds";

    private SecuritySupport() {
    }

    public static Long currentUserId(HttpServletRequest request) {
        // API requests authenticated with a JWT have no browser session. SecurityFilter
        // places the verified identity on the request before dispatching to the resource.
        Object requestUserId = request.getAttribute("loggedInUserId");
        if (requestUserId instanceof Long userId) {
            return userId;
        }
        HttpSession session = request.getSession(false);
        return session == null ? null : (Long) session.getAttribute(USER_ID);
    }

    public static Role currentRole(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object value = session == null ? null : session.getAttribute(ROLE);
        return value instanceof String roleName ? Role.valueOf(roleName) : null;
    }

    public static String csrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        String token = (String) session.getAttribute(CSRF_TOKEN);
        if (token == null) {
            token = UUID.randomUUID().toString();
            session.setAttribute(CSRF_TOKEN, token);
        }
        request.setAttribute(CSRF_TOKEN, token);
        return token;
    }

    public static void rotateCsrfToken(HttpSession session) {
        session.setAttribute(CSRF_TOKEN, UUID.randomUUID().toString());
    }

    public static String safeReturnPath(HttpServletRequest request, String candidate) {
        if (candidate == null || candidate.isBlank() || candidate.contains("\\")
                || candidate.contains("\r") || candidate.contains("\n")) {
            return null;
        }

        try {
            URI uri = new URI(candidate);
            String contextPath = request.getContextPath();
            String requiredPrefix = contextPath.isEmpty() ? "/" : contextPath + "/";
            if (uri.isAbsolute() || uri.getRawAuthority() != null || uri.getRawPath() == null
                    || uri.getRawPath().startsWith("//")
                    || !uri.getRawPath().startsWith(requiredPrefix)) {
                return null;
            }
            return candidate;
        } catch (URISyntaxException exception) {
            return null;
        }
    }
}
