package com.movieticket.api.dto;

import java.util.Map;

public record ApiError(String error, Map<String, String> fields) {
    public ApiError {
        fields = fields == null ? Map.of() : Map.copyOf(fields);
    }
}
