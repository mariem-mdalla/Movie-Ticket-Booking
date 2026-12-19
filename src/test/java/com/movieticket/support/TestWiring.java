package com.movieticket.support;

import com.movieticket.repository.*;
import com.movieticket.service.BookingService;
import jakarta.persistence.EntityManager;
import java.lang.reflect.Field;

public final class TestWiring {
    private TestWiring() {}

    // The container normally injects these private fields. Tests supply them explicitly.
    public static <T> T inject(T target, String name, Object value) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.set(target, value);
                return target;
            } catch (NoSuchFieldException ignored) {
                // Look in the superclass as well, for test repository subclasses.
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        throw new IllegalArgumentException("No field " + name);
    }

    public static BookingService booking(EntityManager em, ReservationSeatRepository seats) {
        BookingService service = new BookingService();
        inject(service, "showtimeRepository", inject(new ShowtimeRepository(), "entityManager", em));
        inject(service, "seatRepository", inject(new SeatRepository(), "entityManager", em));
        inject(service, "reservationRepository", inject(new ReservationRepository(), "entityManager", em));
        inject(service, "reservationSeatRepository", seats);
        inject(service, "userRepository", inject(new UserRepository(), "entityManager", em));
        return service;
    }
}
