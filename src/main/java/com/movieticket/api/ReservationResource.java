package com.movieticket.api;

import com.movieticket.api.dto.ReservationDto;
import com.movieticket.api.dto.ReservationRequest;
import com.movieticket.security.SecuritySupport;
import com.movieticket.service.BookingService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/reservations")
@Produces(MediaType.APPLICATION_JSON)
public class ReservationResource {
    @Inject private BookingService bookingService;
    @Context private HttpServletRequest request;
    @Context private UriInfo uriInfo;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response create(ReservationRequest body) {
        if (body == null) {
            throw new ApiValidationException("A reservation body is required.",
                    java.util.Map.of("body", "Provide showtimeId and seatIds."));
        }
        Long userId = SecuritySupport.currentUserId(request);
        String code = bookingService.reserveSeats(body.showtimeId(), body.seatIds(), userId);
        ReservationDto reservation = bookingService.findByConfirmationCode(code, userId)
                .map(ApiDtoMapper::reservation)
                .orElseThrow(() -> new IllegalStateException("The new reservation could not be loaded."));
        return Response.created(uriInfo.getAbsolutePathBuilder().path(code).build())
                .entity(reservation).build();
    }

    @GET
    @Path("/{code}")
    public ReservationDto get(@PathParam("code") String code) {
        Long userId = SecuritySupport.currentUserId(request);
        return bookingService.findByConfirmationCode(code, userId)
                .map(ApiDtoMapper::reservation)
                .orElseThrow(() -> new NotFoundException("Reservation not found."));
    }
}
