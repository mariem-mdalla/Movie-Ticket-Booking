package com.movieticket.api;

import com.movieticket.api.dto.MovieDto;
import com.movieticket.service.MovieService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/movies")
@Produces(MediaType.APPLICATION_JSON)
public class MovieResource {
    @Inject private MovieService movieService;

    @GET
    public List<MovieDto> listMovies() {
        return movieService.listMovies().stream().map(ApiDtoMapper::movie).toList();
    }
}
