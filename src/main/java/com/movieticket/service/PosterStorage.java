package com.movieticket.service;

import jakarta.servlet.http.Part;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.UUID;

/** Stores small, validated movie poster uploads outside the deployed application files. */
public final class PosterStorage {
    public static final long MAX_FILE_SIZE = 2L * 1024 * 1024;
    private static final int MAX_DIMENSION = 6000;
    private static final long MAX_PIXELS = 12_000_000L;

    private PosterStorage() { }

    public static String store(Part part) throws IOException {
        if (part == null || part.getSize() == 0) return null;
        if (part.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Poster must be 2 MB or smaller.");
        }
        String contentType = part.getContentType();
        if (!"image/jpeg".equalsIgnoreCase(contentType) && !"image/png".equalsIgnoreCase(contentType)) {
            throw new IllegalArgumentException("Choose a JPG or PNG image.");
        }

        byte[] bytes;
        try (var input = part.getInputStream()) {
            bytes = input.readNBytes((int) MAX_FILE_SIZE + 1);
        }
        if (bytes.length == 0 || bytes.length > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Poster must be 2 MB or smaller.");
        }

        String extension = validateImage(bytes);
        String filename = UUID.randomUUID() + extension;
        Path destination = directory().resolve(filename).normalize();
        if (!destination.getParent().equals(directory())) {
            throw new IOException("Poster path is invalid.");
        }
        Files.createDirectories(directory());
        try (var input = new ByteArrayInputStream(bytes)) {
            Files.copy(input, destination);
        }
        return "/posters/" + filename;
    }

    public static Path directory() {
        String configured = System.getProperty("movie.poster.dir");
        Path base = configured == null || configured.isBlank()
                ? Path.of(System.getProperty("user.home"), ".cinema-movie-ticket-booking", "posters")
                : Path.of(configured);
        return base.toAbsolutePath().normalize();
    }

    private static String validateImage(byte[] bytes) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            if (input == null) throw new IllegalArgumentException("The uploaded file is not a readable image.");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IllegalArgumentException("Choose a valid JPG or PNG image.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > MAX_DIMENSION || height > MAX_DIMENSION
                        || (long) width * height > MAX_PIXELS) {
                    throw new IllegalArgumentException("Poster image dimensions are too large.");
                }
                if ("png".equals(format)) return ".png";
                if ("jpeg".equals(format) || "jpg".equals(format)) return ".jpg";
                throw new IllegalArgumentException("Choose a JPG or PNG image.");
            } finally {
                reader.dispose();
            }
        }
    }
}
