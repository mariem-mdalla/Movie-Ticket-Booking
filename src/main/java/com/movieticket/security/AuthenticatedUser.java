package com.movieticket.security;

import com.movieticket.entity.Role;

public record AuthenticatedUser(Long id, String username, Role role) {
}
