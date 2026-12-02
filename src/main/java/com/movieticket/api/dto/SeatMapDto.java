package com.movieticket.api.dto;

import java.util.List;

public record SeatMapDto(ShowtimeDto showtime, List<SeatRowDto> rows) {
    public SeatMapDto {
        rows = List.copyOf(rows);
    }
}
