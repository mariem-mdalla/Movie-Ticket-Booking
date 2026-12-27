package com.movieticket.api;

import com.movieticket.api.dto.ReservationRequest;
import com.movieticket.entity.ReservationStatus;
import com.movieticket.security.SecurityFilter;
import com.movieticket.security.SecuritySupport;
import com.movieticket.security.JwtService;
import com.movieticket.security.ReservationAccessDeniedException;
import com.movieticket.entity.Role;
import com.movieticket.service.*;
import com.movieticket.service.view.ReservationView;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.*;
import jakarta.ws.rs.core.*;
import org.junit.jupiter.api.Test;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import io.jsonwebtoken.security.Keys;
import static com.movieticket.support.TestWiring.inject;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReservationResourceTest {
    private final BookingService service = mock(BookingService.class);
    private final HttpServletRequest request = mock(HttpServletRequest.class);
    private final HttpSession session = mock(HttpSession.class);
    private final ReservationResource resource = inject(inject(new ReservationResource(),
            "bookingService", service), "request", request);

    private void signedIn(String role) {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(SecuritySupport.USER_ID)).thenReturn(7L);
        when(session.getAttribute(SecuritySupport.ROLE)).thenReturn(role);
        when(session.getAttribute(SecuritySupport.CSRF_TOKEN)).thenReturn("token");
    }

    @Test void creates201WithLocation() {
        signedIn("CUSTOMER");
        UriInfo uri = mock(UriInfo.class);
        when(uri.getAbsolutePathBuilder()).thenAnswer(i -> UriBuilder.fromUri(URI.create("http://localhost/api/reservations")));
        inject(resource, "uriInfo", uri);
        when(service.reserveSeats(1L, List.of(2L), 7L)).thenReturn("CODE");
        var time = LocalDateTime.of(2030, 1, 1, 14, 0);
        var view = new ReservationView("CODE", "Film", null, 90, "Room", time, time.plusMinutes(90),
                List.of("A1"), BigDecimal.TEN, BigDecimal.TEN, ReservationStatus.CONFIRMED);
        when(service.findByConfirmationCode("CODE", 7L)).thenReturn(Optional.of(view));
        try (Response response = resource.create(new ReservationRequest(1L, List.of(2L)))) {
            assertEquals(201, response.getStatus());
            assertEquals(URI.create("http://localhost/api/reservations/CODE"), response.getLocation());
        }
    }

    @Test void filterReturns401And403BeforeResource() throws Exception {
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestURI()).thenReturn("/api/reservations");
        when(request.getMethod()).thenReturn("POST");
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(response.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
        FilterChain chain = mock(FilterChain.class);
        SecurityFilter filter = new SecurityFilter();
        filter.doFilter(request, response, chain);
        verify(response).setStatus(401);
        signedIn("ADMIN");
        filter.doFilter(request, response, chain);
        verify(response).setStatus(403); // wrong role is rejected before CSRF
        signedIn("CUSTOMER");
        when(request.getHeader("X-CSRF-Token")).thenReturn("wrong");
        filter.doFilter(request, response, chain);
        verify(response, times(2)).setStatus(403); // one for role, one for CSRF
        verifyNoInteractions(chain);
        when(request.getHeader("X-CSRF-Token")).thenReturn("token");
        filter.doFilter(request, response, chain);
        verify(chain).doFilter(request, response);
    }

    @Test void filterAcceptsValidBearerAndRejectsInvalidBearer() throws Exception {
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestURI()).thenReturn("/api/reservations");
        when(request.getMethod()).thenReturn("POST");
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(response.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
        FilterChain chain = mock(FilterChain.class);
        SecurityFilter filter = new SecurityFilter();
        JwtService jwt = jwtServiceForTest();
        inject(filter, "jwtService", jwt);
        when(request.getHeader("Authorization")).thenReturn("Bearer " + jwt.issue(7L, "mariem", Role.CUSTOMER));
        filter.doFilter(request, response, chain);
        verify(chain).doFilter(request, response); // Bearer auth bypasses session CSRF.

        reset(chain);
        when(request.getHeader("Authorization")).thenReturn("Bearer invalid-token");
        filter.doFilter(request, response, chain);
        verify(response).setStatus(401);
        verifyNoInteractions(chain);
    }

    private JwtService jwtServiceForTest() throws Exception {
        var constructor = JwtService.class.getDeclaredConstructor(
                javax.crypto.SecretKey.class, java.time.Clock.class);
        constructor.setAccessible(true);
        return constructor.newInstance(Keys.hmacShaKeyFor(new byte[32]), java.time.Clock.systemUTC());
    }

    @Test void mapsMissingAndTakenTo404And409() {
        signedIn("CUSTOMER");
        when(service.findByConfirmationCode("missing", 7L)).thenReturn(Optional.empty());
        Throwable missing = assertThrows(jakarta.ws.rs.NotFoundException.class, () -> resource.get("missing"));
        ApiExceptionMapper mapper = new ApiExceptionMapper();
        try (Response notFound = mapper.toResponse(missing);
             Response conflict = mapper.toResponse(new SeatAlreadyTakenException("Seat taken"))) {
            assertEquals(404, notFound.getStatus());
            assertEquals(409, conflict.getStatus());
        }
    }

    @Test void reservationLookupReturns200ForOwnerAndAdmin404ForOtherCustomerAnd401WithoutToken()
            throws Exception {
        var time = LocalDateTime.of(2030, 1, 1, 14, 0);
        var view = new ReservationView("CODE", "Film", null, 90, "Room", time, time.plusMinutes(90),
                List.of("A1"), BigDecimal.TEN, BigDecimal.TEN, ReservationStatus.CONFIRMED);

        assertEquals(200, lookupWithBearer(7L, Role.CUSTOMER, view, false));
        // EJBs can wrap an application exception; ownership denial must still hide the code as 404.
        assertEquals(404, lookupWithBearer(8L, Role.CUSTOMER, view, true));
        assertEquals(200, lookupWithBearer(1L, Role.ADMIN, view, false));
        assertEquals(401, lookupWithoutToken());
    }

    private int lookupWithBearer(Long userId, Role role, ReservationView view, boolean denied)
            throws Exception {
        HttpServletRequest apiRequest = mock(HttpServletRequest.class);
        when(apiRequest.getContextPath()).thenReturn("");
        when(apiRequest.getRequestURI()).thenReturn("/api/reservations/CODE");
        when(apiRequest.getMethod()).thenReturn("GET");
        when(apiRequest.getSession(true)).thenReturn(mock(HttpSession.class));
        JwtService jwt = jwtServiceForTest();
        when(apiRequest.getHeader("Authorization"))
                .thenReturn("Bearer " + jwt.issue(userId, "viewer", role));
        HttpServletResponse apiResponse = mock(HttpServletResponse.class);
        when(apiResponse.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
        FilterChain chain = mock(FilterChain.class);
        SecurityFilter filter = new SecurityFilter();
        inject(filter, "jwtService", jwt);
        filter.doFilter(apiRequest, apiResponse, chain);
        verify(chain).doFilter(apiRequest, apiResponse);
        when(apiRequest.getAttribute("loggedInUserId")).thenReturn(userId);

        BookingService lookupService = mock(BookingService.class);
        if (denied) {
            when(lookupService.findByConfirmationCode("CODE", userId))
                    .thenThrow(new jakarta.ejb.EJBException(new ReservationAccessDeniedException()));
        } else {
            when(lookupService.findByConfirmationCode("CODE", userId)).thenReturn(Optional.of(view));
        }
        ReservationResource apiResource = inject(inject(new ReservationResource(),
                "bookingService", lookupService), "request", apiRequest);
        try {
            assertNotNull(apiResource.get("CODE"));
            return 200;
        } catch (Throwable failure) {
            try (Response mapped = new ApiExceptionMapper().toResponse(failure)) {
                return mapped.getStatus();
            }
        }
    }

    private int lookupWithoutToken() throws Exception {
        HttpServletRequest apiRequest = mock(HttpServletRequest.class);
        when(apiRequest.getContextPath()).thenReturn("");
        when(apiRequest.getRequestURI()).thenReturn("/api/reservations/CODE");
        when(apiRequest.getMethod()).thenReturn("GET");
        HttpServletResponse apiResponse = mock(HttpServletResponse.class);
        when(apiResponse.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
        SecurityFilter filter = new SecurityFilter();
        inject(filter, "jwtService", jwtServiceForTest());
        filter.doFilter(apiRequest, apiResponse, mock(FilterChain.class));
        verify(apiResponse).setStatus(401);
        return 401;
    }
}
