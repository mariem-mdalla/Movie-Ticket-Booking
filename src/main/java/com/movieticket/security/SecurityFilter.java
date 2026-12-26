package com.movieticket.security;

import com.movieticket.entity.Role;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.inject.Inject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@WebFilter("/*")
public class SecurityFilter implements Filter {
    @Inject
    private JwtService jwtService;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String method = request.getMethod();
        boolean stateChanging = !("GET".equals(method) || "HEAD".equals(method)
                || "OPTIONS".equals(method));

        String contextPath = request.getContextPath();
        String requestPath = request.getRequestURI().substring(contextPath.length());
        boolean apiRequest = requestPath.equals("/api") || requestPath.startsWith("/api/");
        if (apiRequest) {
            filterApiRequest(request, response, chain, requestPath, method, stateChanging);
            return;
        }

        if (stateChanging && !hasValidCsrfToken(request, false)) {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute(SecuritySupport.CSRF_TOKEN) != null) {
                request.setAttribute(SecuritySupport.CSRF_TOKEN,
                        session.getAttribute(SecuritySupport.CSRF_TOKEN));
            } else {
                SecuritySupport.csrfToken(request);
            }
            forbidden(request, response, "Your form expired. Please reload the page and try again.");
            return;
        }
        if (stateChanging) {
            HttpSession session = request.getSession(false);
            request.setAttribute(SecuritySupport.CSRF_TOKEN,
                    session.getAttribute(SecuritySupport.CSRF_TOKEN));
        } else {
            SecuritySupport.csrfToken(request);
        }

        HttpSession session = request.getSession(false);
        Long userId = session == null ? null : (Long) session.getAttribute(SecuritySupport.USER_ID);
        String roleName = session == null ? null : (String) session.getAttribute(SecuritySupport.ROLE);
        String username = session == null ? null : (String) session.getAttribute(SecuritySupport.USERNAME);
        request.setAttribute("loggedInUserId", userId);
        request.setAttribute("loggedInUsername", username);
        request.setAttribute("loggedInRole", roleName);

        String path = request.getServletPath();
        boolean myPath = path.equals("/my") || path.startsWith("/my/");
        boolean adminPath = path.equals("/admin") || path.startsWith("/admin/");
        boolean loginRequired = myPath || adminPath
                || "/book".equals(path) || "/reservation".equals(path);
        boolean adminRequired = adminPath;
        boolean customerRequired = myPath;
        boolean bookingRoleAllowed = !"/book".equals(path)
                || Role.CUSTOMER.name().equals(roleName) || Role.ADMIN.name().equals(roleName);

        if (loginRequired && userId == null) {
            if ("/book".equals(path) && "POST".equals(method)) {
                redirectAnonymousBookingToSeats(request, response, contextPath);
                return;
            }
            String requestedPath = contextPath + request.getRequestURI().substring(contextPath.length());
            if (request.getQueryString() != null && !request.getQueryString().isBlank()) {
                requestedPath += "?" + request.getQueryString();
            }
            String encodedReturn = URLEncoder.encode(requestedPath, StandardCharsets.UTF_8);
            response.sendRedirect(contextPath + "/login?returnTo=" + encodedReturn);
            return;
        }
        if ((adminRequired && !Role.ADMIN.name().equals(roleName))
                || (customerRequired && !Role.CUSTOMER.name().equals(roleName))
                || !bookingRoleAllowed) {
            forbidden(request, response, "You do not have permission to access that page.");
            return;
        }

        chain.doFilter(request, response);
    }

    private void filterApiRequest(HttpServletRequest request, HttpServletResponse response,
                                  FilterChain chain, String path, String method,
                                  boolean stateChanging) throws IOException, ServletException {
        boolean login = "POST".equals(method) && "/api/auth/login".equals(path);
        HttpSession session = request.getSession(false);
        String authorization = request.getHeader("Authorization");
        boolean bearerPresented = authorization != null
                && authorization.regionMatches(true, 0, "Bearer", 0, 6);
        String bearer = JwtService.bearerToken(authorization);
        JwtIdentity jwtIdentity = bearer == null || jwtService == null ? null
                : jwtService.verify(bearer).orElse(null);
        if (bearerPresented && jwtIdentity == null) {
            writeApiError(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentication is required.");
            return;
        }
        Long userId = jwtIdentity != null ? jwtIdentity.userId()
                : session == null ? null : (Long) session.getAttribute(SecuritySupport.USER_ID);
        String role = jwtIdentity != null ? jwtIdentity.role().name()
                : session == null ? null : (String) session.getAttribute(SecuritySupport.ROLE);
        request.setAttribute("loggedInUserId", userId);
        request.setAttribute("loggedInUsername", session == null ? null
                : session.getAttribute(SecuritySupport.USERNAME));
        if (jwtIdentity != null) request.setAttribute("loggedInUsername", jwtIdentity.username());
        request.setAttribute("loggedInRole", role);

        boolean reservationRead = "GET".equals(method)
                && path.startsWith("/api/reservations/");
        boolean reservationCreate = "POST".equals(method)
                && ("/api/reservations".equals(path) || "/api/reservations/".equals(path));
        if (reservationRead || reservationCreate) {
            if (userId == null) {
                writeApiError(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentication is required.");
                return;
            }
            if (reservationCreate && !Role.CUSTOMER.name().equals(role)) {
                writeApiError(response, HttpServletResponse.SC_FORBIDDEN, "A customer account is required.");
                return;
            }
        }

        if (stateChanging && !login && jwtIdentity == null && !hasValidCsrfToken(request, true)) {
            writeApiError(response, HttpServletResponse.SC_FORBIDDEN, "A valid CSRF token is required.");
            return;
        }
        if (stateChanging && !login && jwtIdentity == null) {
            request.setAttribute(SecuritySupport.CSRF_TOKEN,
                    request.getSession(false).getAttribute(SecuritySupport.CSRF_TOKEN));
        } else if (!stateChanging) {
            SecuritySupport.csrfToken(request);
        }
        chain.doFilter(request, response);
    }

    private void writeApiError(HttpServletResponse response, int status, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"error\":\"" + jsonEscape(message) + "\",\"fields\":{}}");
    }

    private String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\r", "\\r").replace("\n", "\\n");
    }

    private void redirectAnonymousBookingToSeats(HttpServletRequest request,
                                                 HttpServletResponse response,
                                                 String contextPath) throws IOException {
        Long showtimeId = positiveLong(request.getParameter("showtimeId"));
        String returnTo = contextPath + "/showtimes";
        if (showtimeId != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute(SecuritySupport.PENDING_BOOKING_SHOWTIME_ID, showtimeId);
            session.setAttribute(SecuritySupport.PENDING_BOOKING_SEAT_IDS,
                    selectedSeatIds(request.getParameterValues("seatIds")));
            returnTo = contextPath + "/showtimes/seats?id=" + showtimeId;
        }
        String loginUrl = contextPath + "/login?reason=booking&returnTo="
                + URLEncoder.encode(returnTo, StandardCharsets.UTF_8);
        response.sendRedirect(response.encodeRedirectURL(loginUrl));
    }

    private Long positiveLong(String value) {
        try {
            long parsed = Long.parseLong(value);
            return parsed > 0 ? parsed : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private List<Long> selectedSeatIds(String[] values) {
        if (values == null || values.length == 0 || values.length > 6) return List.of();
        List<Long> ids = new ArrayList<>();
        for (String value : values) {
            Long id = positiveLong(value);
            if (id == null) return List.of();
            ids.add(id);
        }
        if (new HashSet<>(ids).size() != ids.size()) return List.of();
        return List.copyOf(ids);
    }

    private boolean hasValidCsrfToken(HttpServletRequest request, boolean api) throws IOException, ServletException {
        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase(java.util.Locale.ROOT)
                .startsWith("multipart/form-data")) {
            request.getParts();
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String expected = (String) session.getAttribute(SecuritySupport.CSRF_TOKEN);
        String supplied = api ? request.getHeader("X-CSRF-Token")
                : request.getParameter(SecuritySupport.CSRF_PARAMETER);
        return expected != null && supplied != null
                && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                supplied.getBytes(StandardCharsets.UTF_8));
    }

    private void forbidden(HttpServletRequest request, HttpServletResponse response,
                           String message) throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(request, response);
    }
}
