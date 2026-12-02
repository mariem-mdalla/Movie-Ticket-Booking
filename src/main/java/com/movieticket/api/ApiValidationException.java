package com.movieticket.api;

import java.util.Map;

public class ApiValidationException extends RuntimeException {
    private final Map<String, String> fields;

    public ApiValidationException(String message, Map<String, String> fields) {
        super(message);
        this.fields = fields == null ? Map.of() : Map.copyOf(fields);
    }

    public Map<String, String> getFields() {
        return fields;
    }
}
