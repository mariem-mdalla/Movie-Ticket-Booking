package com.movieticket.repository;

import com.movieticket.service.BookingService;
import com.movieticket.support.TestWiring;
import com.movieticket.support.TestDatabase;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import static com.movieticket.support.TestWiring.inject;
import static org.junit.jupiter.api.Assertions.*;

class ReservationRepositoryTest {
    @Test void findsReservationByNamedConfirmationCode() {
        try (TestDatabase db = new TestDatabase()) {
            var fixture = db.seed();
            String code;
            try (EntityManager em = db.open()) {
                em.getTransaction().begin();
                var seats = inject(new ReservationSeatRepository(), "entityManager", em);
                BookingService service = TestWiring.booking(em, seats);
                code = service.reserveSeats(fixture.showtimeId(), java.util.List.of(fixture.seatId()), fixture.userId());
                em.getTransaction().commit();
            }
            try (EntityManager em = db.open()) {
                var repository = inject(new ReservationRepository(), "entityManager", em);
                assertEquals(code, repository.findByConfirmationCode(code).orElseThrow().getConfirmationCode());
                assertTrue(repository.findByConfirmationCode("missing").isEmpty());
            }
        }
    }
}
