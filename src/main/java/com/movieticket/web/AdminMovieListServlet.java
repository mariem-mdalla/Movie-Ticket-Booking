package com.movieticket.web;

import com.movieticket.security.SecuritySupport;
import com.movieticket.service.AdminService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/movies")
public class AdminMovieListServlet extends HttpServlet {
    @Inject private AdminService adminService;

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("movies", adminService.listMovies(SecuritySupport.currentUserId(request)));
        request.getRequestDispatcher("/WEB-INF/views/admin-movies.jsp").forward(request, response);
    }
}
