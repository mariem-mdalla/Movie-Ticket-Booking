package com.movieticket.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

final class SeedSettings {
    private static final Properties SETTINGS = load();

    private SeedSettings() {}

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream stream = SeedSettings.class.getResourceAsStream("/cinema.properties")) {
            if (stream == null) throw new IllegalStateException("Missing cinema settings.");
            properties.load(stream);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read cinema settings.", e);
        }
    }

    static boolean development() {
        return "development".equals(SETTINGS.getProperty("environment"));
    }

    static boolean samplesEnabled() {
        String override = System.getenv("CINEMA_SEED_SAMPLES");
        return Boolean.parseBoolean(override == null ? SETTINGS.getProperty("seed.samples") : override);
    }
}
