package com.movieticket.security;

import com.movieticket.entity.Role;

public record JwtIdentity(Long userId, String username, Role role) {}
