package com.movieticket.api.dto;

public record LoginResponse(String username, String role, String csrfToken,
                            String accessToken, String tokenType, long expiresInSeconds) {
}
