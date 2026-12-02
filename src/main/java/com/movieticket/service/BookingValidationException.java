package com.movieticket.service;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class BookingValidationException extends IllegalArgumentException {
    public BookingValidationException(String message) {
        super(message);
    }
}
