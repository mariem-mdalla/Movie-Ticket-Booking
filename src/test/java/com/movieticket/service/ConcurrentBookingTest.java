package com.movieticket.service;

import com.movieticket.repository.ReservationSeatRepository;
import com.movieticket.support.TestDatabase;
import com.movieticket.support.TestWiring;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.concurrent.*;
import static com.movieticket.support.TestWiring.inject;
import static org.junit.jupiter.api.Assertions.*;

class ConcurrentBookingTest {
    // Both transactions read the free seat before either inserts. Without the unique
    // constraint on (showtime_id, seat_id), both inserts could commit and this test
    // would fail its one-success, one-conflict and one-row assertions.
    private static class SynchronizedSeatRepository extends ReservationSeatRepository {
        private final CountDownLatch checked;
        SynchronizedSeatRepository(EntityManager em, CountDownLatch checked) {
            inject(this, "entityManager", em);
            this.checked = checked;
        }
        @Override public List<Long> findTakenSeatIds(Long showtimeId) {
            List<Long> result = super.findTakenSeatIds(showtimeId);
            checked.countDown();
            try {
                if (!checked.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("Both reads did not arrive");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
            return result;
        }
    }

    @Test void concurrentBookingsCommitExactlyOneSeat() throws Exception {
        try (TestDatabase db = new TestDatabase()) {
            var fixture = db.seed();
            CountDownLatch checked = new CountDownLatch(2);
            try (ExecutorService workers = Executors.newFixedThreadPool(2)) {
                Callable<Boolean> book = () -> {
                    try (EntityManager em = db.open()) {
                        var tx = em.getTransaction();
                        tx.begin();
                        try {
                            var seats = new SynchronizedSeatRepository(em, checked);
                            var service = TestWiring.booking(em, seats);
                            service.reserveSeats(fixture.showtimeId(), List.of(fixture.seatId()), fixture.userId());
                            tx.commit();
                            return true;
                        } catch (SeatAlreadyTakenException e) {
                            if (tx.isActive()) tx.rollback();
                            return false;
                        } catch (RuntimeException e) {
                            if (tx.isActive()) tx.rollback();
                            throw e;
                        }
                    }
                };
                Future<Boolean> first = workers.submit(book);
                Future<Boolean> second = workers.submit(book);
                boolean a = first.get(30, TimeUnit.SECONDS);
                boolean b = second.get(30, TimeUnit.SECONDS);
                assertNotEquals(a, b, "One booking must succeed and one must get SeatAlreadyTakenException");
            }
            try (EntityManager em = db.open()) {
                long count = em.createQuery("SELECT COUNT(rs) FROM ReservationSeat rs", Long.class).getSingleResult();
                assertEquals(1L, count);
                long reservations = em.createQuery("SELECT COUNT(r) FROM Reservation r", Long.class).getSingleResult();
                assertEquals(1L, reservations, "The losing transaction must roll back its reservation too");
            }
        }
    }
}
