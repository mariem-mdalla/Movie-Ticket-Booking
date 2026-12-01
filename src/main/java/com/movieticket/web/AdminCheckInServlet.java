package com.movieticket.web;

import com.movieticket.security.SecuritySupport;
import com.movieticket.service.AdminService;
import com.movieticket.service.view.CheckInOutcome;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/check-in")
public class AdminCheckInServlet extends HttpServlet {
    @Inject private AdminService adminService;

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String code = request.getParameter("code");
        if (code != null && !code.isBlank()) {
            var reservation = adminService.findReservation(SecuritySupport.currentUserId(request), code.trim());
            if (reservation.isEmpty()) request.setAttribute("notFound", true);
            else request.setAttribute("reservation", reservation.get());
        }
        String result = request.getParameter("result");
        if ("CHECKED_IN".equals(result)) request.setAttribute("message", "Customer checked in.");
        else if ("ALREADY_CHECKED_IN".equals(result)) request.setAttribute("message", "This reservation was already checked in.");
        else if ("CANCELLED".equals(result)) request.setAttribute("message", "Cancelled reservations cannot be checked in.");
        else if ("NOT_CONFIRMED".equals(result)) request.setAttribute("message", "Only confirmed reservations can be checked in.");
        request.getRequestDispatcher("/WEB-INF/views/admin-check-in.jsp").forward(request, response);
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String code = request.getParameter("code");
        CheckInOutcome outcome = adminService.checkInReservation(
                SecuritySupport.currentUserId(request), code == null ? "" : code.trim());
        String result = outcome.name();
        response.sendRedirect(request.getContextPath() + "/admin/check-in?code="
                + java.net.URLEncoder.encode(code == null ? "" : code.trim(), java.nio.charset.StandardCharsets.UTF_8)
                + "&result=" + result);
    }
}
