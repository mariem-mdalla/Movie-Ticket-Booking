package com.movieticket.api;

import com.movieticket.api.dto.LoginRequest;
import com.movieticket.api.dto.LoginResponse;
import com.movieticket.security.AuthenticatedUser;
import com.movieticket.security.SecuritySupport;
import com.movieticket.security.JwtService;
import com.movieticket.service.AuthService;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Optional;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {
    @Inject private AuthService authService;
    @Inject private JwtService jwtService;
    @Context private HttpServletRequest request;

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response login(LoginRequest body) {
        Optional<AuthenticatedUser> result = body == null ? Optional.empty()
                : authService.authenticate(body.username(), body.password());
        if (result.isEmpty()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new com.movieticket.api.dto.ApiError("Username or password is incorrect.",
                            java.util.Map.of())).build();
        }

        HttpSession previous = request.getSession(false);
        if (previous != null) previous.invalidate();
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        AuthenticatedUser user = result.get();
        session.setAttribute(SecuritySupport.USER_ID, user.id());
        session.setAttribute(SecuritySupport.USERNAME, user.username());
        session.setAttribute(SecuritySupport.ROLE, user.role().name());
        SecuritySupport.rotateCsrfToken(session);
        String token = jwtService.issue(user.id(), user.username(), user.role());
        return Response.ok(new LoginResponse(user.username(), user.role().name(),
                (String) session.getAttribute(SecuritySupport.CSRF_TOKEN),
                token, "Bearer", JwtService.LIFETIME_SECONDS)).build();
    }

    @POST
    @Path("/logout")
    public Response logout() {
        String token = JwtService.bearerToken(request.getHeader("Authorization"));
        if (token != null) jwtService.revoke(token);
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return Response.noContent().build();
    }
}
