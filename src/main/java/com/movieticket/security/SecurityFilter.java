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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.net.URLEncoder;

@WebFilter("/*")
public class SecurityFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String method = request.getMethod();
        boolean stateChanging = !("GET".equals(method) || "HEAD".equals(method)
                || "OPTIONS".equals(method));

        if (stateChanging && !hasValidCsrfToken(request)) {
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
        boolean customerRequired = "/book".equals(path) || myPath;

        if (loginRequired && userId == null) {
            String contextPath = request.getContextPath();
            String requestedPath = contextPath + request.getRequestURI().substring(contextPath.length());
            if (request.getQueryString() != null && !request.getQueryString().isBlank()) {
                requestedPath += "?" + request.getQueryString();
            }
            String encodedReturn = URLEncoder.encode(requestedPath, StandardCharsets.UTF_8);
            response.sendRedirect(contextPath + "/login?returnTo=" + encodedReturn);
            return;
        }
        if ((adminRequired && !Role.ADMIN.name().equals(roleName))
                || (customerRequired && !Role.CUSTOMER.name().equals(roleName))) {
            forbidden(request, response, "You do not have permission to access that page.");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean hasValidCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String expected = (String) session.getAttribute(SecuritySupport.CSRF_TOKEN);
        String supplied = request.getParameter(SecuritySupport.CSRF_PARAMETER);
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
