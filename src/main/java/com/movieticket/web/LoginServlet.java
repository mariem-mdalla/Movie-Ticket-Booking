package com.movieticket.web;

import com.movieticket.security.AuthenticatedUser;
import com.movieticket.security.SecuritySupport;
import com.movieticket.service.AuthService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Inject
    private AuthService authService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("returnTo", safeReturnPath(request, request.getParameter("returnTo")));
        if ("booking".equals(request.getParameter("reason"))) {
            request.setAttribute("loginReason", "booking");
            request.setAttribute("notice", "Please sign in to complete your reservation. Your screening and available seat selections will be restored.");
        } else if ("1".equals(request.getParameter("registered"))) {
            request.setAttribute("notice", "Your account is ready. Please log in.");
        }
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String returnTo = safeReturnPath(request, request.getParameter("returnTo"));
        String loginReason = "booking".equals(request.getParameter("reason")) ? "booking" : null;
        Map<String, String> errors = new LinkedHashMap<>();
        if (username == null || username.isBlank()) {
            errors.put("username", "Enter your username.");
        }
        if (password == null || password.isEmpty()) {
            errors.put("password", "Enter your password.");
        }
        if (!errors.isEmpty()) {
            showForm(request, response, username, returnTo, loginReason, errors);
            return;
        }

        Optional<AuthenticatedUser> authenticated = authService.authenticate(username, password);
        if (authenticated.isEmpty()) {
            errors.put("password", "Username or password is incorrect.");
            showForm(request, response, username, returnTo, loginReason, errors);
            return;
        }

        // A new session identifier prevents a visitor's pre-login session ID from surviving login.
        request.changeSessionId();
        HttpSession session = request.getSession(false);
        AuthenticatedUser user = authenticated.get();
        session.setAttribute(SecuritySupport.USER_ID, user.id());
        session.setAttribute(SecuritySupport.USERNAME, user.username());
        session.setAttribute(SecuritySupport.ROLE, user.role().name());
        SecuritySupport.rotateCsrfToken(session);

        String destination = returnTo == null
                ? request.getContextPath() + (user.role() == com.movieticket.entity.Role.ADMIN
                        ? "/admin" : "/showtimes")
                : returnTo;
        response.sendRedirect(response.encodeRedirectURL(destination));
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
                          String username, String returnTo, String loginReason,
                          Map<String, String> errors)
            throws ServletException, IOException {
        request.setAttribute("usernameValue", username == null ? "" : username.trim());
        request.setAttribute("returnTo", returnTo);
        request.setAttribute("loginReason", loginReason);
        if ("booking".equals(loginReason)) {
            request.setAttribute("notice", "Please sign in to complete your reservation. Your screening and available seat selections will be restored.");
        }
        request.setAttribute("errors", errors);
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    private String safeReturnPath(HttpServletRequest request, String candidate) {
        return SecuritySupport.safeReturnPath(request, candidate);
    }
}
