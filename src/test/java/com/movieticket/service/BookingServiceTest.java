package com.movieticket.service;

import com.movieticket.entity.*;
import com.movieticket.repository.*;
import com.movieticket.security.ReservationAccessDeniedException;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import static com.movieticket.support.TestWiring.inject;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {
    private final ShowtimeRepository showtimes = mock(ShowtimeRepository.class);
    private final SeatRepository seats = mock(SeatRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final BookingService service = inject(inject(inject(new BookingService(),
            "showtimeRepository", showtimes), "seatRepository", seats), "userRepository", users);

    @Test void rejectsInvalidSeatCountsAndDuplicates() {
        for (List<Long> ids : List.of(List.<Long>of(), List.of(1L, 1L),
                List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L))) {
            assertThrows(BookingValidationException.class, () -> service.reserveSeats(1L, ids, 2L));
        }
        assertThrows(BookingValidationException.class, () -> service.reserveSeats(1L, null, 2L));
        verifyNoInteractions(showtimes);
    }

    @Test void rejectsUnknownShowtime() {
        when(showtimes.findWithMovieAndAuditorium(1L)).thenReturn(Optional.empty());
        assertThrows(ShowtimeNotFoundException.class,
                () -> service.reserveSeats(1L, List.of(3L), 2L));
    }

    @Test void rejectsSeatOutsideAuditorium() {
        Showtime show = mock(Showtime.class);
        Auditorium room = mock(Auditorium.class);
        when(show.getAuditorium()).thenReturn(room);
        when(room.getId()).thenReturn(4L);
        when(showtimes.findWithMovieAndAuditorium(1L)).thenReturn(Optional.of(show));
        when(users.findById(2L)).thenReturn(Optional.of(new User()));
        when(seats.findByIdsAndAuditoriumId(List.of(3L), 4L)).thenReturn(List.of());
        assertThrows(BookingValidationException.class,
                () -> service.reserveSeats(1L, List.of(3L), 2L));
    }

    @Test void allowsOwnerAndAdminButRefusesAnotherCustomer() {
        User owner = mock(User.class);
        when(owner.getId()).thenReturn(1L);
        when(owner.getRole()).thenReturn(Role.CUSTOMER);
        User admin = mock(User.class);
        when(admin.getRole()).thenReturn(Role.ADMIN);
        User other = mock(User.class);
        when(other.getId()).thenReturn(2L);
        when(other.getRole()).thenReturn(Role.CUSTOMER);
        Reservation reservation = new Reservation();
        reservation.setUser(owner);
        assertDoesNotThrow(() -> service.assertCanView(reservation, owner));
        assertDoesNotThrow(() -> service.assertCanView(reservation, admin));
        assertThrows(ReservationAccessDeniedException.class, () -> service.assertCanView(reservation, other));
    }
}
