package com.movieticket.web;

import com.movieticket.service.MovieService;
import com.movieticket.service.ShowtimeService;
import com.movieticket.session.BrowsingPreferences;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;

import static com.movieticket.support.TestWiring.inject;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShowtimeListServletTest {

    @Test
    void explicitDateWinsThenRememberedDateThenTodayIsUsed() throws Exception {
        LocalDate explicitDate = LocalDate.of(2027, 1, 5);
        LocalDate olderRememberedDate = LocalDate.of(2026, 12, 20);
        BrowsingPreferences preferences = new BrowsingPreferences();
        preferences.setLastProgrammeDate(olderRememberedDate);

        assertEquals(explicitDate, selectedDate(explicitDate.toString(), preferences, explicitDate));
        assertEquals(explicitDate, preferences.getLastProgrammeDate());

        LocalDate laterRememberedDate = LocalDate.of(2027, 1, 8);
        preferences.setLastProgrammeDate(laterRememberedDate);
        assertEquals(laterRememberedDate, selectedDate(null, preferences, laterRememberedDate));

        LocalDate today = LocalDate.now();
        assertEquals(today, selectedDate(null, new BrowsingPreferences(), today));
    }

    private LocalDate selectedDate(String dateParameter, BrowsingPreferences preferences,
                                   LocalDate expectedServiceDate) throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        ShowtimeService showtimeService = mock(ShowtimeService.class);
        MovieService movieService = mock(MovieService.class);
        when(request.getParameter("date")).thenReturn(dateParameter);
        when(request.getParameter("movieId")).thenReturn(null);
        when(request.getRequestDispatcher("/WEB-INF/views/showtimes.jsp")).thenReturn(dispatcher);
        when(showtimeService.listShowtimes(expectedServiceDate, null)).thenReturn(List.of());

        ShowtimeListServlet servlet = inject(inject(inject(new TestableShowtimeListServlet(),
                "showtimeService", showtimeService), "movieService", movieService),
                "browsingPreferences", preferences);
        ((TestableShowtimeListServlet) servlet).get(request, response);

        ArgumentCaptor<Object> selectedDate = ArgumentCaptor.forClass(Object.class);
        verify(request).setAttribute(eq("selectedDate"), selectedDate.capture());
        verify(showtimeService).listShowtimes(expectedServiceDate, null);
        return (LocalDate) selectedDate.getValue();
    }

    private static class TestableShowtimeListServlet extends ShowtimeListServlet {
        void get(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }
    }
}
