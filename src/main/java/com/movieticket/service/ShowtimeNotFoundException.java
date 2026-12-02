package com.movieticket.service;

import jakarta.ejb.ApplicationException;

/** Typed absence so HTTP adapters can distinguish a missing screening from invalid booking input. */
@ApplicationException(rollback = true)
public class ShowtimeNotFoundException extends IllegalArgumentException {
    public ShowtimeNotFoundException() {
        super("That showtime could not be found.");
    }
}
