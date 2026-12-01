package com.movieticket.security;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class ReservationAccessDeniedException extends RuntimeException {

    public ReservationAccessDeniedException() {
        super("You are not allowed to view that reservation.");
    }
}
