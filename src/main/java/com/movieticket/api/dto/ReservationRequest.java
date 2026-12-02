package com.movieticket.api.dto;

import java.util.List;

public record ReservationRequest(Long showtimeId, List<Long> seatIds) {
}
