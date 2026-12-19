package com.movieticket.support;

import com.movieticket.entity.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

public final class TestDatabase implements AutoCloseable {
    private final EntityManagerFactory factory = Persistence.createEntityManagerFactory(
            "MovieTicketBookingTestPU", Map.of("jakarta.persistence.jdbc.url",
                    "jdbc:h2:mem:cinema_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=15000"));

    public EntityManager open() { return factory.createEntityManager(); }

    public record Fixture(Long showtimeId, Long seatId, Long userId) {}

    public Fixture seed() {
        try (EntityManager em = open()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            try {
                User user = new User();
                user.setUsername("customer");
                user.setPasswordHash("test");
                user.setRole(Role.CUSTOMER);
                em.persist(user);
                Movie movie = new Movie();
                movie.setTitle("Test film");
                movie.setDurationMinutes(90);
                em.persist(movie);
                Auditorium room = new Auditorium();
                room.setName("Room A");
                em.persist(room);
                Seat seat = new Seat();
                seat.setAuditorium(room);
                seat.setRowLabel("A");
                seat.setSeatNumber(1);
                em.persist(seat);
                Showtime show = new Showtime();
                show.setMovie(movie);
                show.setAuditorium(room);
                show.setStartTime(LocalDateTime.of(2030, 1, 1, 14, 0));
                show.setPrice(new BigDecimal("10.00"));
                em.persist(show);
                tx.commit();
                return new Fixture(show.getId(), seat.getId(), user.getId());
            } catch (RuntimeException e) {
                if (tx.isActive()) tx.rollback();
                throw e;
            }
        }
    }

    @Override public void close() { factory.close(); }
}
