package com.movieticket.api.dto;

import com.movieticket.entity.ReservationStatus;

import java.math.BigDecimal;
import java.util.List;

public record ReservationDto(String confirmationCode, String movieTitle, String posterUrl,
                             String auditoriumName, String startTime, String endTime,
                             List<String> seats, int seatCount, BigDecimal pricePerSeat,
                             BigDecimal totalPrice, ReservationStatus status) {
    public ReservationDto {
        seats = List.copyOf(seats);
    }
}
