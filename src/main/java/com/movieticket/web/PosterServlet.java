package com.movieticket.web;

import com.movieticket.service.PosterStorage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

@WebServlet("/posters/*")
public class PosterServlet extends HttpServlet {
    private static final Pattern POSTER_NAME = Pattern.compile("/[0-9a-fA-F-]{36}\\.(?:jpg|png)");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || !POSTER_NAME.matcher(pathInfo).matches()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String filename = pathInfo.substring(1);
        Path base = PosterStorage.directory();
        Path poster = base.resolve(filename).normalize();
        if (!poster.startsWith(base) || !Files.isRegularFile(poster)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(filename.endsWith(".png") ? "image/png" : "image/jpeg");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "public, max-age=86400");
        response.setContentLengthLong(Files.size(poster));
        try (var input = Files.newInputStream(poster); var output = response.getOutputStream()) {
            input.transferTo(output);
        }
    }
}
