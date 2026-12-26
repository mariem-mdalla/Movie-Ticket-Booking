package com.movieticket.web;

import com.movieticket.security.SecuritySupport;
import com.movieticket.service.ShowtimeService;
import com.movieticket.service.AdminService;
import com.movieticket.entity.Role;
import com.movieticket.service.view.SeatMapView;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@WebServlet("/showtimes/seats")
public class SeatMapServlet extends HttpServlet {

    @Inject
    private ShowtimeService showtimeService;
    @Inject
    private AdminService adminService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idValue = request.getParameter("id");
        if (idValue == null || idValue.isBlank()) {
            showError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "A showtime id is required.");
            return;
        }

        long id;
        try {
            id = Long.parseLong(idValue);
            if (id < 1) {
                throw new NumberFormatException("id must be positive");
            }
        } catch (NumberFormatException exception) {
            showError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "The showtime id must be a positive number.");
            return;
        }

        Optional<SeatMapView> seatMap = showtimeService.findSeatMap(id);
        if (seatMap.isEmpty()) {
            showError(request, response, HttpServletResponse.SC_NOT_FOUND,
                    "That showtime could not be found.");
            return;
        }

        request.setAttribute("seatMap", seatMap.get());
        if (SecuritySupport.currentRole(request) == Role.ADMIN) {
            request.setAttribute("bookingCustomers",
                    adminService.listCustomers(SecuritySupport.currentUserId(request)));
        }
        restorePendingBooking(request, id, seatMap.get());
        request.getRequestDispatcher("/WEB-INF/views/seats.jsp").forward(request, response);
    }

    private void restorePendingBooking(HttpServletRequest request, long showtimeId,
                                       SeatMapView seatMap) {
        var session = request.getSession(false);
        if (session == null) return;
        Object pendingShowtime = session.getAttribute(SecuritySupport.PENDING_BOOKING_SHOWTIME_ID);
        if (!(pendingShowtime instanceof Long pendingId) || pendingId != showtimeId) return;

        Object pendingSeats = session.getAttribute(SecuritySupport.PENDING_BOOKING_SEAT_IDS);
        Set<Long> requested = pendingSeats instanceof List<?> list
                ? list.stream().filter(Long.class::isInstance).map(Long.class::cast)
                        .collect(java.util.stream.Collectors.toSet())
                : Set.of();
        Set<Long> available = new HashSet<>();
        seatMap.getRows().forEach(row -> row.getSeats().forEach(seat -> {
            if (!seat.isTaken() && requested.contains(seat.getId())) available.add(seat.getId());
        }));
        request.setAttribute("restoredSeatIds", String.join(",",
                available.stream().map(String::valueOf).toList()));
        session.removeAttribute(SecuritySupport.PENDING_BOOKING_SHOWTIME_ID);
        session.removeAttribute(SecuritySupport.PENDING_BOOKING_SEAT_IDS);
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           int status, String message) throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
    }
}
