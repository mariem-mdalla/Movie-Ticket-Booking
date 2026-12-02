package com.movieticket.api.dto;

public record LoginResponse(String username, String role, String csrfToken) {
}
