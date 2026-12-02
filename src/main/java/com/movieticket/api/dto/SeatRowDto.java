package com.movieticket.api.dto;

import java.util.List;

public record SeatRowDto(String label, List<SeatDto> seats) {
    public SeatRowDto {
        seats = List.copyOf(seats);
    }
}
