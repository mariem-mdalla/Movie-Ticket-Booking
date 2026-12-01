package com.movieticket.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.movieticket.entity.Role;
import com.movieticket.entity.User;
import com.movieticket.repository.UserRepository;
import com.movieticket.security.AuthenticatedUser;
import com.movieticket.security.UsernameAlreadyTakenException;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

@Stateless
public class AuthService {

    private static final int BCRYPT_COST = 10;
    @Inject
    private UserRepository userRepository;

    public void registerCustomer(String username, String password) {
        String normalizedUsername = normalizeUsername(username);
        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new UsernameAlreadyTakenException();
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setPasswordHash(hashPassword(password));
        user.setRole(Role.CUSTOMER);
        try {
            userRepository.saveAndFlush(user);
        } catch (PersistenceException exception) {
            if (isUniqueConstraintViolation(exception)) {
                throw new UsernameAlreadyTakenException();
            }
            throw exception;
        }
    }

    public Optional<AuthenticatedUser> authenticate(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }
        Optional<User> foundUser = userRepository.findByUsername(normalizeUsername(username));
        if (foundUser.isEmpty()) {
            return Optional.empty();
        }

        User user = foundUser.get();
        char[] passwordChars = password.toCharArray();
        try {
            boolean verified = BCrypt.verifyer()
                    .verify(passwordChars, user.getPasswordHash())
                    .verified;
            if (!verified) {
                return Optional.empty();
            }
            return Optional.of(new AuthenticatedUser(user.getId(), user.getUsername(), user.getRole()));
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }

    public void ensureSeededAccount(String username, String password, Role role) {
        String normalizedUsername = normalizeUsername(username);
        Optional<User> existing = userRepository.findByUsername(normalizedUsername);
        if (existing.isPresent()) {
            User user = existing.get();
            user.setPasswordHash(hashPassword(password));
            user.setRole(role);
            return;
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setPasswordHash(hashPassword(password));
        user.setRole(role);
        userRepository.saveAndFlush(user);
    }

    public static String normalizeUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private String hashPassword(String password) {
        char[] passwordChars = password.toCharArray();
        try {
            return BCrypt.withDefaults().hashToString(BCRYPT_COST, passwordChars);
        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }

    private boolean isUniqueConstraintViolation(Throwable exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof SQLException sqlException
                    && "23505".equals(sqlException.getSQLState())) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
