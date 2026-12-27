package com.movieticket.api;

import com.movieticket.api.dto.ApiError;
import com.movieticket.service.SeatAlreadyTakenException;
import com.movieticket.service.ShowtimeNotFoundException;
import com.movieticket.security.ReservationAccessDeniedException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;
import java.util.NoSuchElementException;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable failure) {
        if (causedByReservationAccessDenied(failure)) {
            return response(404, "Resource not found.", Map.of());
        }
        if (failure instanceof SeatAlreadyTakenException) {
            return response(409, failure.getMessage(), Map.of());
        }
        if (failure instanceof ShowtimeNotFoundException
                || failure instanceof NoSuchElementException
                || failure instanceof jakarta.ws.rs.NotFoundException) {
            return response(404, "Resource not found.", Map.of());
        }
        if (failure instanceof ApiValidationException validation) {
            return response(400, validation.getMessage(), validation.getFields());
        }
        if (failure instanceof IllegalArgumentException) {
            String message = failure.getMessage() == null ? "The request is invalid." : failure.getMessage();
            return response(400, message, Map.of("request", message));
        }
        if (failure instanceof SecurityException) {
            return response(403, "You do not have permission to perform this action.", Map.of());
        }
        if (failure instanceof WebApplicationException web) {
            int status = web.getResponse() == null ? 500 : web.getResponse().getStatus();
            String message = status == 404 ? "Resource not found."
                    : status == 400 ? "The request is invalid."
                    : "The request could not be completed.";
            return response(status, message, Map.of());
        }
        return response(500, "An unexpected server error occurred.", Map.of());
    }

    private boolean causedByReservationAccessDenied(Throwable failure) {
        for (Throwable current = failure; current != null && current.getCause() != current;
             current = current.getCause()) {
            if (current instanceof ReservationAccessDeniedException) {
                return true;
            }
        }
        return false;
    }

    private Response response(int status, String message, Map<String, String> fields) {
        return Response.status(status).type(MediaType.APPLICATION_JSON)
                .entity(new ApiError(message == null ? "The request could not be completed." : message,
                        fields)).build();
    }
}
