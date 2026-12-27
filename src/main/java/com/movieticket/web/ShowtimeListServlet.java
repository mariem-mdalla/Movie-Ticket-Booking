package com.movieticket.web;

import com.movieticket.service.ShowtimeService;
import com.movieticket.service.MovieService;
import com.movieticket.session.BrowsingPreferences;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;

@WebServlet("/showtimes")
public class ShowtimeListServlet extends HttpServlet {

    @Inject
    private ShowtimeService showtimeService;
    @Inject
    private MovieService movieService;
    @Inject
    private BrowsingPreferences browsingPreferences;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String dateValue = request.getParameter("date");
        LocalDate date = null;
        if (dateValue != null) {
            try {
                date = LocalDate.parse(dateValue);
                date.plusDays(1);
                browsingPreferences.setLastProgrammeDate(date);
            } catch (DateTimeException exception) {
                showError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                        "The date must use YYYY-MM-DD format.");
                return;
            }
        }

        LocalDate selectedDate = date != null ? date : browsingPreferences.getLastProgrammeDate();
        if (selectedDate == null) {
            selectedDate = LocalDate.now();
        }
        Long movieId = parseMovieId(request.getParameter("movieId"));
        if (request.getParameter("movieId") != null && movieId == null) {
            showError(request, response, HttpServletResponse.SC_BAD_REQUEST,
                    "The selected movie is invalid.");
            return;
        }
        if (movieId != null) {
            var selectedMovie = movieService.findMovie(movieId);
            if (selectedMovie.isEmpty()) {
                showError(request, response, HttpServletResponse.SC_NOT_FOUND,
                        "That movie could not be found.");
                return;
            }
            request.setAttribute("selectedMovie", selectedMovie.get());
        }
        request.setAttribute("selectedDate", selectedDate);
        request.setAttribute("selectedMovieId", movieId);
        request.setAttribute("showtimes", showtimeService.listShowtimes(selectedDate, movieId));
        request.getRequestDispatcher("/WEB-INF/views/showtimes.jsp").forward(request, response);
    }

    private Long parseMovieId(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            long id = Long.parseLong(raw);
            return id > 0 ? id : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           int status, String message) throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
    }
}
