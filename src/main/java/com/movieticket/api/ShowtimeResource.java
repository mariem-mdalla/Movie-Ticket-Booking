package com.movieticket.api;

import com.movieticket.api.dto.SeatMapDto;
import com.movieticket.api.dto.ShowtimeDto;
import com.movieticket.service.ShowtimeService;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.NotFoundException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/showtimes")
@Produces(MediaType.APPLICATION_JSON)
public class ShowtimeResource {
    @Inject private ShowtimeService showtimeService;

    @GET
    public List<ShowtimeDto> listShowtimes(@QueryParam("movie") Long movieId,
                                          @QueryParam("date") String dateText) {
        if (movieId != null && movieId < 1) {
            throw new ApiValidationException("Movie ID must be a positive integer.",
                    java.util.Map.of("movie", "Choose a valid movie ID."));
        }
        LocalDate date = null;
        if (dateText != null && !dateText.isBlank()) {
            try {
                date = LocalDate.parse(dateText);
            } catch (DateTimeParseException exception) {
                throw new ApiValidationException("Date must use YYYY-MM-DD format.",
                        java.util.Map.of("date", "Enter a valid date in YYYY-MM-DD format."));
            }
        }
        return showtimeService.listShowtimes(date, movieId).stream()
                .map(ApiDtoMapper::showtime).toList();
    }

    @GET
    @Path("/{id}/seats")
    public SeatMapDto seats(@PathParam("id") Long showtimeId) {
        return showtimeService.findSeatMap(showtimeId).map(ApiDtoMapper::seatMap)
                .orElseThrow(() -> new NotFoundException("Showtime not found."));
    }
}
