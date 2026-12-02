package com.movieticket.api;

import com.movieticket.api.dto.MovieDto;
import com.movieticket.api.dto.ReservationDto;
import com.movieticket.api.dto.SeatDto;
import com.movieticket.api.dto.SeatMapDto;
import com.movieticket.api.dto.SeatRowDto;
import com.movieticket.api.dto.ShowtimeDto;
import com.movieticket.entity.Movie;
import com.movieticket.service.view.ReservationView;
import com.movieticket.service.view.SeatMapView;
import com.movieticket.service.view.ShowtimeView;

import java.util.List;

final class ApiDtoMapper {
    private ApiDtoMapper() { }

    static MovieDto movie(Movie movie) {
        return new MovieDto(movie.getId(), movie.getTitle(), movie.getDescription(),
                movie.getDurationMinutes(), movie.getRating(), movie.getPosterUrl());
    }

    static ShowtimeDto showtime(ShowtimeView view) {
        return new ShowtimeDto(view.getId(), view.getMovieTitle(), view.getAuditoriumName(),
                view.getStartTime().toString(), view.getEndTime().toString(),
                view.getDurationMinutes(), view.getAgeClassification(), view.getPrice());
    }

    static SeatMapDto seatMap(SeatMapView view) {
        ShowtimeDto showtime = showtime(view.getShowtime());
        List<SeatRowDto> rows = view.getRows().stream().map(row -> new SeatRowDto(row.getLabel(),
                row.getSeats().stream().map(seat -> new SeatDto(seat.getId(),
                        seat.getSeatNumber(), seat.isTaken())).toList())).toList();
        return new SeatMapDto(showtime, rows);
    }

    static ReservationDto reservation(ReservationView view) {
        return new ReservationDto(view.getConfirmationCode(), view.getMovieTitle(),
                view.getPosterUrl(), view.getAuditoriumName(), view.getStartTime().toString(),
                view.getEndTime().toString(), view.getSeatLabels(), view.getSeatCount(),
                view.getPricePerSeat(), view.getTotalPrice(), view.getStatus());
    }
}
