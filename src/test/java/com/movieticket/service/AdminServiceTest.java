package com.movieticket.service;

import com.movieticket.entity.*;
import com.movieticket.repository.*;
import com.movieticket.service.view.CheckInOutcome;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static com.movieticket.support.TestWiring.inject;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminServiceTest {
    private final UserRepository users = mock(UserRepository.class);
    private final ReservationRepository reservations = mock(ReservationRepository.class);
    private final AdminService service = inject(inject(new AdminService(), "userRepository", users),
            "reservationRepository", reservations);

    @Test void refusesNonAdmin() {
        User customer = new User();
        customer.setRole(Role.CUSTOMER);
        when(users.findById(1L)).thenReturn(Optional.of(customer));
        assertThrows(SecurityException.class, () -> service.checkInReservation(1L, "CODE"));
        verifyNoInteractions(reservations);
    }

    @Test void checkInOnlyChangesConfirmedReservations() {
        User admin = new User();
        admin.setRole(Role.ADMIN);
        when(users.findById(1L)).thenReturn(Optional.of(admin));
        Reservation reservation = new Reservation();
        reservation.setStatus(ReservationStatus.CONFIRMED);
        when(reservations.findByConfirmationCode("CODE")).thenReturn(Optional.of(reservation));
        assertEquals(CheckInOutcome.CHECKED_IN, service.checkInReservation(1L, "CODE"));
        assertEquals(ReservationStatus.CHECKED_IN, reservation.getStatus());
        assertEquals(CheckInOutcome.ALREADY_CHECKED_IN, service.checkInReservation(1L, "CODE"));
        assertEquals(ReservationStatus.CHECKED_IN, reservation.getStatus());
        reservation.setStatus(ReservationStatus.CANCELLED);
        assertEquals(CheckInOutcome.CANCELLED, service.checkInReservation(1L, "CODE"));
        assertEquals(ReservationStatus.CANCELLED, reservation.getStatus());
    }
}
