package com.movieticket.config;

import com.movieticket.entity.Role;
import com.movieticket.service.AuthService;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;

@Singleton
@Startup
public class DemoAccountsInitializer {

    @Inject
    private AuthService authService;

    @PostConstruct
    public void initialize() {
        if (!SeedSettings.development() || !SeedSettings.samplesEnabled()) return;
        // These credentials are for local development and classroom demonstrations only.
        authService.ensureSeededAccount("admin", "Admin123!", Role.ADMIN);
        authService.ensureSeededAccount("admin2", "Admin456!", Role.ADMIN);
        authService.ensureSeededAccount("demo-customer", "Customer123!", Role.CUSTOMER);
    }
}
