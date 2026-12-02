package com.movieticket.api.dto;

public record MovieDto(Long id, String title, String description, int durationMinutes,
                       String ageClassification, String posterUrl) {
}
