package com.movieticket.repository;

import com.movieticket.entity.Movie;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class MovieRepository {

    @PersistenceContext(unitName = "MovieTicketBookingDevPU")
    private EntityManager entityManager;

    public List<Movie> findAll() {
        return entityManager.createQuery(
                "SELECT movie FROM Movie movie ORDER BY movie.title ASC",
                Movie.class
        ).getResultList();
    }

    public Optional<Movie> findLatestWithPoster() {
        return entityManager.createQuery(
                        "SELECT movie FROM Movie movie " +
                                "WHERE movie.posterUrl IS NOT NULL " +
                                "AND TRIM(movie.posterUrl) <> '' " +
                                "ORDER BY movie.id DESC",
                        Movie.class
                )
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
    }

    public void save(Movie movie) {
        entityManager.persist(movie);
    }

    public Optional<Movie> findById(Long id) {
        return Optional.ofNullable(entityManager.find(Movie.class, id));
    }

    public void update(Movie movie) {
        entityManager.merge(movie);
    }
}
