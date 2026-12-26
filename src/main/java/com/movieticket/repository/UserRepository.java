package com.movieticket.repository;

import com.movieticket.entity.User;
import com.movieticket.entity.Role;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.Optional;
import java.util.List;

@ApplicationScoped
public class UserRepository {

    @PersistenceContext(unitName = "MovieTicketBookingPU")
    private EntityManager entityManager;

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(entityManager.find(User.class, id));
    }

    public Optional<User> findByUsername(String username) {
        return entityManager.createQuery(
                        "SELECT user FROM User user WHERE user.username = :username",
                        User.class
                )
                .setParameter("username", username)
                .getResultStream()
                .findFirst();
    }

    public List<User> findByRole(Role role) {
        return entityManager.createQuery(
                        "SELECT user FROM User user WHERE user.role = :role ORDER BY user.username",
                        User.class)
                .setParameter("role", role)
                .getResultList();
    }

    public void save(User user) {
        entityManager.persist(user);
    }

    public void saveAndFlush(User user) {
        entityManager.persist(user);
        entityManager.flush();
    }
}
