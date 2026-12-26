package com.movieticket.service;

import com.movieticket.entity.Auditorium;
import com.movieticket.entity.Movie;
import com.movieticket.entity.Reservation;
import com.movieticket.entity.ReservationStatus;
import com.movieticket.entity.Role;
import com.movieticket.entity.Showtime;
import com.movieticket.entity.User;
import com.movieticket.repository.AuditoriumRepository;
import com.movieticket.repository.MovieRepository;
import com.movieticket.repository.ReservationRepository;
import com.movieticket.repository.ShowtimeRepository;
import com.movieticket.repository.UserRepository;
import com.movieticket.service.view.AdminReservationView;
import com.movieticket.service.view.CheckInOutcome;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Stateless
public class AdminService {
    public static final BigDecimal MIN_TICKET_PRICE = new BigDecimal("0.01");
    public static final BigDecimal MAX_TICKET_PRICE = new BigDecimal("100.00");
    public static final int MIN_SHOWTIME_TURNAROUND_MINUTES = 20;
    private static final DateTimeFormatter SCREENING_TIME_FORMAT =
            DateTimeFormatter.ofPattern("EEE d MMM HH:mm", java.util.Locale.ENGLISH);
    @Inject private UserRepository userRepository;
    @Inject private MovieRepository movieRepository;
    @Inject private AuditoriumRepository auditoriumRepository;
    @Inject private ShowtimeRepository showtimeRepository;
    @Inject private ReservationRepository reservationRepository;

    public List<Movie> listMovies(Long actingUserId) {
        requireAdmin(actingUserId);
        return movieRepository.findAll();
    }

    public Optional<Movie> findMovie(Long actingUserId, Long movieId) {
        requireAdmin(actingUserId);
        return movieRepository.findById(movieId);
    }

    public void saveMovie(Long actingUserId, Long movieId, String title, String description,
                          int durationMinutes, String rating, String posterUrl) {
        requireAdmin(actingUserId);
        Movie movie;
        if (movieId == null) {
            movie = new Movie();
        } else {
            movie = movieRepository.findById(movieId)
                    .orElseThrow(() -> new java.util.NoSuchElementException("Movie not found."));
        }
        movie.setTitle(title);
        movie.setDescription(description);
        movie.setDurationMinutes(durationMinutes);
        movie.setRating(rating);
        movie.setPosterUrl(posterUrl);
        if (movieId == null) movieRepository.save(movie);
        else movieRepository.update(movie);
    }

    public List<Auditorium> listAuditoriums(Long actingUserId) {
        requireAdmin(actingUserId);
        return auditoriumRepository.findAll();
    }

    public List<User> listCustomers(Long actingUserId) {
        requireAdmin(actingUserId);
        return userRepository.findByRole(Role.CUSTOMER);
    }

    public void createShowtime(Long actingUserId, Long movieId, Long auditoriumId,
                               LocalDateTime startTime, BigDecimal price) {
        requireAdmin(actingUserId);
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Movie not found."));
        Auditorium auditorium = auditoriumRepository.findByIdForUpdate(auditoriumId)
                .orElseThrow(() -> new java.util.NoSuchElementException("Room not found."));
        if (startTime == null || price == null || price.compareTo(MIN_TICKET_PRICE) < 0
                || price.compareTo(MAX_TICKET_PRICE) > 0
                || price.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Enter a valid start time and a price from 0.01 to 100.00 per seat.");
        }
        LocalDateTime candidateEnd = startTime.plusMinutes(movie.getDurationMinutes());
        LocalDateTime candidateEndWithTurnaround = candidateEnd.plusMinutes(MIN_SHOWTIME_TURNAROUND_MINUTES);
        for (Showtime existing : showtimeRepository.findByAuditoriumId(auditoriumId)) {
            LocalDateTime existingStart = existing.getStartTime();
            LocalDateTime existingEnd = existing.calculateEndTime();
            LocalDateTime existingEndWithTurnaround =
                    existingEnd.plusMinutes(MIN_SHOWTIME_TURNAROUND_MINUTES);
            if (startTime.isBefore(existingEndWithTurnaround)
                    && existingStart.isBefore(candidateEndWithTurnaround)) {
                throw new IllegalArgumentException("" + auditorium.getName()
                        + " already has a screening from " + existingStart.format(SCREENING_TIME_FORMAT)
                        + " to " + existingEnd.format(SCREENING_TIME_FORMAT)
                        + ". Keep at least " + MIN_SHOWTIME_TURNAROUND_MINUTES
                        + " minutes clear between screenings.");
            }
        }
        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setAuditorium(auditorium);
        showtime.setStartTime(startTime);
        showtime.setPrice(price);
        showtimeRepository.save(showtime);
    }

    public Optional<AdminReservationView> findReservation(Long actingUserId, String code) {
        requireAdmin(actingUserId);
        return reservationRepository.findByConfirmationCode(code).map(this::toAdminView);
    }

    public CheckInOutcome checkInReservation(Long actingUserId, String code) {
        requireAdmin(actingUserId);
        Optional<Reservation> found = reservationRepository.findByConfirmationCode(code);
        if (found.isEmpty()) return CheckInOutcome.NOT_FOUND;
        Reservation reservation = found.get();
        if (reservation.getStatus() == ReservationStatus.CHECKED_IN) {
            return CheckInOutcome.ALREADY_CHECKED_IN;
        }
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            return CheckInOutcome.CANCELLED;
        }
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            return CheckInOutcome.NOT_CONFIRMED;
        }

        // The earlier checks guarantee that only CONFIRMED reaches this transition.
        // The entity is managed in this EJB transaction, so JPA saves this change at commit.
        reservation.setStatus(ReservationStatus.CHECKED_IN);
        return CheckInOutcome.CHECKED_IN;
    }

    private void requireAdmin(Long actingUserId) {
        User user = actingUserId == null ? null : userRepository.findById(actingUserId).orElse(null);
        if (user == null || user.getRole() != Role.ADMIN) {
            throw new SecurityException("Administrator access is required for this operation.");
        }
    }

    private AdminReservationView toAdminView(Reservation reservation) {
        Showtime showtime = reservation.getShowtime();
        List<String> labels = reservation.getReservationSeats().stream()
                .map(item -> item.getSeat().getRowLabel() + item.getSeat().getSeatNumber())
                .sorted(Comparator.naturalOrder()).toList();
        return new AdminReservationView(reservation.getConfirmationCode(),
                reservation.getUser().getUsername(), showtime.getMovie().getTitle(),
                showtime.getAuditorium().getName(), showtime.getStartTime(),
                showtime.calculateEndTime(), labels, reservation.getStatus());
    }
}
