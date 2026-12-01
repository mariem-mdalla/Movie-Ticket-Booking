package com.movieticket.security;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class UsernameAlreadyTakenException extends RuntimeException {

    public UsernameAlreadyTakenException() {
        super("That username is already taken.");
    }
}
