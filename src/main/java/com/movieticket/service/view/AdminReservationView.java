package com.movieticket.service.view;

import com.movieticket.entity.ReservationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.time.format.DateTimeFormatter;

/** JavaBean display data so JSP Expression Language can read every property. */
public class AdminReservationView {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);

    private final String confirmationCode;
    private final String customerUsername;
    private final String movieTitle;
    private final String auditoriumName;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final List<String> seatLabels;
    private final ReservationStatus status;

    public AdminReservationView(String confirmationCode, String customerUsername,
                                String movieTitle, String auditoriumName,
                                LocalDateTime startTime, LocalDateTime endTime,
                                List<String> seatLabels, ReservationStatus status) {
        this.confirmationCode = confirmationCode;
        this.customerUsername = customerUsername;
        this.movieTitle = movieTitle;
        this.auditoriumName = auditoriumName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.seatLabels = List.copyOf(seatLabels);
        this.status = status;
    }

    public String getConfirmationCode() { return confirmationCode; }
    public String getCustomerUsername() { return customerUsername; }
    public String getMovieTitle() { return movieTitle; }
    public String getAuditoriumName() { return auditoriumName; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public List<String> getSeatLabels() { return seatLabels; }
    public ReservationStatus getStatus() { return status; }
    public String getDisplayDate() { return startTime.format(DATE_FORMAT); }
    public String getDisplayStartTime() { return startTime.format(TIME_FORMAT); }
    public String getDisplayEndTime() { return endTime.format(TIME_FORMAT); }
    public boolean isCheckInAllowed() { return status == ReservationStatus.CONFIRMED; }
}
