package com.movieticket.web;

import com.movieticket.security.ReservationAccessDeniedException;
import com.movieticket.security.SecuritySupport;
import com.movieticket.service.BookingService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/my/reservations")
public class MyReservationsServlet extends HttpServlet {

    @Inject
    private BookingService bookingService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("reservations",
                    bookingService.findMyReservations(SecuritySupport.currentUserId(request)));
            request.getRequestDispatcher("/WEB-INF/views/my-reservations.jsp")
                    .forward(request, response);
        } catch (ReservationAccessDeniedException exception) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            request.setAttribute("errorMessage", "You cannot view this reservation list.");
            request.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(request, response);
        }
    }
}
