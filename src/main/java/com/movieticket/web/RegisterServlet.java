package com.movieticket.web;

import com.movieticket.security.SecuritySupport;
import com.movieticket.security.AuthenticatedUser;
import com.movieticket.security.UsernameAlreadyTakenException;
import com.movieticket.service.AuthService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_BCRYPT_BYTES = 72;

    @Inject
    private AuthService authService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("returnTo", safeReturnPath(request, request.getParameter("returnTo")));
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmation = request.getParameter("confirmPassword");
        String returnTo = safeReturnPath(request, request.getParameter("returnTo"));
        Map<String, String> errors = validate(username, password, confirmation);

        if (!errors.isEmpty()) {
            showForm(request, response, username, returnTo, errors);
            return;
        }

        try {
            authService.registerCustomer(username, password);
        } catch (UsernameAlreadyTakenException exception) {
            errors.put("username", "That username is already taken.");
            showForm(request, response, username, returnTo, errors);
            return;
        }

        AuthenticatedUser user = authService.authenticate(username, password)
                .orElseThrow(() -> new IllegalStateException("New customer account could not be signed in."));
        HttpSession session = request.getSession(false);
        if (session == null) {
            session = request.getSession(true);
        }
        request.changeSessionId();
        session.setAttribute(SecuritySupport.USER_ID, user.id());
        session.setAttribute(SecuritySupport.USERNAME, user.username());
        session.setAttribute(SecuritySupport.ROLE, user.role().name());
        SecuritySupport.rotateCsrfToken(session);

        String destination = request.getContextPath() + "/my/reservations";
        response.sendRedirect(response.encodeRedirectURL(destination));
    }

    private Map<String, String> validate(String username, String password, String confirmation) {
        Map<String, String> errors = new LinkedHashMap<>();
        String cleanedUsername = username == null ? "" : username.trim();
        if (!cleanedUsername.matches("[A-Za-z0-9._-]{3,80}")) {
            errors.put("username", "Use 3–80 letters, numbers, dots, dashes, or underscores.");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            errors.put("password", "Use at least 8 characters.");
        } else if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BCRYPT_BYTES) {
            errors.put("password", "Use no more than 72 UTF-8 bytes.");
        }
        if (confirmation == null || !confirmation.equals(password)) {
            errors.put("confirmPassword", "The passwords do not match.");
        }
        return errors;
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
                          String username, String returnTo, Map<String, String> errors)
            throws ServletException, IOException {
        request.setAttribute("usernameValue", username == null ? "" : username.trim());
        request.setAttribute("returnTo", returnTo);
        request.setAttribute("errors", errors);
        request.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(request, response);
    }

    private String safeReturnPath(HttpServletRequest request, String candidate) {
        return SecuritySupport.safeReturnPath(request, candidate);
    }
}
