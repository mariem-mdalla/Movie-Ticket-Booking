package com.movieticket.repository;

import com.movieticket.entity.Reservation;
import com.movieticket.entity.ReservationSeat;
import com.movieticket.entity.Showtime;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Subgraph;

import java.util.Optional;
import java.util.List;

@ApplicationScoped
public class ReservationRepository {

    @PersistenceContext(unitName = "MovieTicketBookingDevPU")
    private EntityManager entityManager;

    public void save(Reservation reservation) {
        entityManager.persist(reservation);
    }

    public Optional<Reservation> findByConfirmationCode(String code) {
        return entityManager.createQuery(
                        "SELECT reservation FROM Reservation reservation " +
                                "WHERE reservation.confirmationCode = :code",
                        Reservation.class
                )
                .setParameter("code", code)
                .setHint("jakarta.persistence.fetchgraph", createReservationGraph())
                .getResultStream()
                .findFirst();
    }

    public List<Reservation> findByUserIdNewestFirst(Long userId) {
        return entityManager.createQuery(
                        "SELECT DISTINCT reservation FROM Reservation reservation " +
                                "WHERE reservation.user.id = :userId " +
                                "ORDER BY reservation.createdAt DESC",
                        Reservation.class
                )
                .setParameter("userId", userId)
                .setHint("jakarta.persistence.fetchgraph", createReservationGraph())
                .getResultList();
    }

    private EntityGraph<Reservation> createReservationGraph() {
        EntityGraph<Reservation> graph = entityManager.createEntityGraph(Reservation.class);
        Subgraph<Showtime> showtimeGraph = graph.addSubgraph("showtime", Showtime.class);
        showtimeGraph.addAttributeNodes("movie", "auditorium");
        graph.addAttributeNodes("user");
        Subgraph<ReservationSeat> reservationSeatsGraph =
                graph.addSubgraph("reservationSeats", ReservationSeat.class);
        reservationSeatsGraph.addAttributeNodes("seat");
        return graph;
    }
}
