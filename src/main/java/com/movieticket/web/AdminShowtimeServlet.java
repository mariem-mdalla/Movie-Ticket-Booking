package com.movieticket.web;

import com.movieticket.security.SecuritySupport;
import com.movieticket.service.AdminService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@WebServlet("/admin/showtimes/new")
public class AdminShowtimeServlet extends HttpServlet {
    @Inject private AdminService adminService;

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long userId = SecuritySupport.currentUserId(request);
        request.setAttribute("turnaroundMinutes", AdminService.MIN_SHOWTIME_TURNAROUND_MINUTES);
        request.setAttribute("movies", adminService.listMovies(userId));
        request.setAttribute("auditoriums", adminService.listAuditoriums(userId));
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object errors = session.getAttribute("showtimeErrors");
            Object values = session.getAttribute("showtimeValues");
            if (errors instanceof Map<?, ?> map) request.setAttribute("errors", map);
            if (values instanceof Map<?, ?> map) request.setAttribute("values", map);
            session.removeAttribute("showtimeErrors"); session.removeAttribute("showtimeValues");
        }
        request.getRequestDispatcher("/WEB-INF/views/admin-showtime-form.jsp").forward(request, response);
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Map<String, String> errors = new HashMap<>();
        Long movieId = parsePositiveId(request.getParameter("movieId"));
        Long auditoriumId = parsePositiveId(request.getParameter("auditoriumId"));
        if (movieId == null) errors.put("movieId", "Choose a movie.");
        if (auditoriumId == null) errors.put("auditoriumId", "Choose a room.");

        String startTimeText = request.getParameter("startTime");
        LocalDateTime startTime = null;
        if (startTimeText == null || startTimeText.isBlank()) {
            errors.put("startTime", "Start time is required.");
        } else {
            try {
                startTime = LocalDateTime.parse(startTimeText);
            } catch (DateTimeParseException exception) {
                errors.put("startTime", "Enter a valid start time.");
            }
        }
        String priceText = request.getParameter("price");
        BigDecimal price = null;
        if (priceText == null || priceText.isBlank()) {
            errors.put("price", "Price is required.");
        } else {
            try {
                price = new BigDecimal(priceText);
            } catch (NumberFormatException exception) {
                errors.put("price", "Enter a valid price.");
            }
        }
        if (price != null && price.compareTo(AdminService.MIN_TICKET_PRICE) < 0) {
            errors.put("price", "Price must be at least 0.01.");
        } else if (price != null && price.compareTo(AdminService.MAX_TICKET_PRICE) > 0) {
            errors.put("price", "Price cannot be more than 100.00 per seat.");
        } else if (price != null && price.stripTrailingZeros().scale() > 2) {
            errors.put("price", "Use no more than two digits after the decimal point.");
        }

        // Save the invalid fields for one GET, so validation feedback follows POST/Redirect/GET.
        if (!errors.isEmpty()) {
            saveFormState(request, errors);
            response.sendRedirect(request.getContextPath() + "/admin/showtimes/new");
            return;
        }

        try {
            adminService.createShowtime(SecuritySupport.currentUserId(request), movieId,
                    auditoriumId, startTime, price);
            response.sendRedirect(request.getContextPath() + "/admin/showtimes/new?created=1");
        } catch (NoSuchElementException | IllegalArgumentException exception) {
            errors.put("general", exception.getMessage());
            saveFormState(request, errors);
            response.sendRedirect(request.getContextPath() + "/admin/showtimes/new");
        }
    }

    private void saveFormState(HttpServletRequest request, Map<String, String> errors) {
        HttpSession session = request.getSession();
        session.setAttribute("showtimeErrors", errors);
        Map<String, String> values = new HashMap<>();
        for (String field : new String[]{"movieId", "auditoriumId", "startTime", "price"}) {
            String value = request.getParameter(field);
            values.put(field, value == null ? "" : value);
        }
        session.setAttribute("showtimeValues", values);
    }

    private Long parsePositiveId(String text) {
        try {
            long id = Long.parseLong(text);
            return id > 0 ? id : null;
        } catch (RuntimeException exception) {
            return null;
        }
    }
}
