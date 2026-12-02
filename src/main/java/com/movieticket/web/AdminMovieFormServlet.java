package com.movieticket.web;

import com.movieticket.security.SecuritySupport;
import com.movieticket.service.AdminService;
import com.movieticket.service.PosterStorage;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@WebServlet("/admin/movies/form")
@MultipartConfig(maxFileSize = 10L * 1024 * 1024, maxRequestSize = 11L * 1024 * 1024)
public class AdminMovieFormServlet extends HttpServlet {
    @Inject private AdminService adminService;

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseId(request.getParameter("id"));
        if (request.getParameter("id") != null && id == null) { notFound(request, response); return; }
        if (id != null) {
            var movie = adminService.findMovie(SecuritySupport.currentUserId(request), id);
            if (movie.isEmpty()) { notFound(request, response); return; }
            request.setAttribute("movie", movie.get());
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object values = session.getAttribute("adminMovieValues");
            Object errors = session.getAttribute("adminMovieErrors");
            if (values instanceof Map<?, ?> map) request.setAttribute("values", map);
            if (errors instanceof Map<?, ?> map) request.setAttribute("errors", map);
            session.removeAttribute("adminMovieValues"); session.removeAttribute("adminMovieErrors");
        }
        request.getRequestDispatcher("/WEB-INF/views/admin-movie-form.jsp").forward(request, response);
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        Long id = parseId(request.getParameter("id"));
        if (request.getParameter("id") != null && id == null) {
            response.sendRedirect(request.getContextPath() + "/admin/movies/form?id="
                    + java.net.URLEncoder.encode(request.getParameter("id"), java.nio.charset.StandardCharsets.UTF_8));
            return;
        }
        Map<String, String> errors = new HashMap<>();
        String title = value(request, "title");
        String durationRaw = value(request, "durationMinutes");
        Integer duration = null;
        if (title.isBlank()) errors.put("title", "Enter a movie title.");
        else if (title.trim().length() > 200) errors.put("title", "Use 200 characters or fewer.");
        if (durationRaw.isBlank()) errors.put("durationMinutes", "Enter the duration in minutes.");
        else try {
            duration = Integer.valueOf(durationRaw);
            if (duration < 1 || duration > 400) errors.put("durationMinutes", "Use a value from 1 to 400.");
        } catch (NumberFormatException exception) {
            errors.put("durationMinutes", "Enter a whole number from 1 to 400.");
        }
        String posterUrl = value(request, "posterUrl").trim();
        if (posterUrl.isBlank() && id != null) {
            posterUrl = adminService.findMovie(SecuritySupport.currentUserId(request), id)
                    .map(com.movieticket.entity.Movie::getPosterUrl).orElse("");
        }
        if (!posterUrl.isBlank() && !isAllowedPosterUrl(posterUrl)) {
            errors.put("posterUrl", "Use an http(s) poster URL or upload a JPG/PNG image.");
        }
        if (!errors.isEmpty()) {
            HttpSession session = request.getSession();
            session.setAttribute("adminMovieErrors", errors);
            Map<String, String> values = new java.util.HashMap<>();
            values.put("id", value(request, "id")); values.put("title", title);
            values.put("description", value(request, "description")); values.put("durationMinutes", durationRaw);
            values.put("rating", value(request, "rating")); values.put("posterUrl", posterUrl);
            session.setAttribute("adminMovieValues", values);
            response.sendRedirect(request.getContextPath() + "/admin/movies/form" + (id == null ? "" : "?id=" + id));
            return;
        }
        try {
            String uploadedPoster = PosterStorage.store(request.getPart("posterFile"));
            if (uploadedPoster != null) posterUrl = uploadedPoster;
            adminService.saveMovie(SecuritySupport.currentUserId(request), id, title.trim(),
                    value(request, "description").trim(), duration, value(request, "rating").trim(),
                    posterUrl);
            response.sendRedirect(request.getContextPath() + "/admin/movies?updated=1");
        } catch (IllegalArgumentException exception) {
            errors.put("posterFile", exception.getMessage());
            HttpSession session = request.getSession();
            session.setAttribute("adminMovieErrors", errors);
            Map<String, String> values = new java.util.HashMap<>();
            values.put("id", value(request, "id")); values.put("title", title);
            values.put("description", value(request, "description")); values.put("durationMinutes", durationRaw);
            values.put("rating", value(request, "rating")); values.put("posterUrl", posterUrl);
            session.setAttribute("adminMovieValues", values);
            response.sendRedirect(request.getContextPath() + "/admin/movies/form" + (id == null ? "" : "?id=" + id));
        } catch (NoSuchElementException exception) {
            response.sendRedirect(request.getContextPath() + "/admin/movies/form?id=" + id);
        }
    }

    private String value(HttpServletRequest request, String name) {
        String value = request.getParameter(name); return value == null ? "" : value;
    }
    private boolean isAllowedPosterUrl(String value) {
        if (value.matches("/posters/[0-9a-fA-F-]{36}\\.(?:jpg|png)")) return true;
        try {
            URI uri = URI.create(value);
            return uri.getHost() != null && ("http".equalsIgnoreCase(uri.getScheme())
                    || "https".equalsIgnoreCase(uri.getScheme()));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
    private Long parseId(String raw) {
        try { long id = Long.parseLong(raw); return id > 0 ? id : null; }
        catch (RuntimeException exception) { return null; }
    }
    private void notFound(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setStatus(404); request.setAttribute("errorMessage", "That movie could not be found.");
        request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
    }
}
