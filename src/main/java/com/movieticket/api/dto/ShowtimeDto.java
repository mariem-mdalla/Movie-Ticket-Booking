package com.movieticket.api.dto;

import java.math.BigDecimal;

public record ShowtimeDto(Long id, String movieTitle, String auditoriumName,
                          String startTime, String endTime, int durationMinutes,
                          String ageClassification, BigDecimal price) {
}
