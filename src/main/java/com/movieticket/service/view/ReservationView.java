package com.movieticket.service.view;

import com.movieticket.entity.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class ReservationView {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);

    private final String confirmationCode;
    private final String movieTitle;
    private final String posterUrl;
    private final int durationMinutes;
    private final String auditoriumName;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final List<String> seatLabels;
    private final BigDecimal totalPrice;
    private final BigDecimal pricePerSeat;
    private final int seatCount;
    private final ReservationStatus status;

    public ReservationView(String confirmationCode, String movieTitle, String posterUrl,
                           int durationMinutes, String auditoriumName,
                           LocalDateTime startTime, LocalDateTime endTime,
                           List<String> seatLabels, BigDecimal totalPrice,
                           BigDecimal pricePerSeat,
                           ReservationStatus status) {
        this.confirmationCode = confirmationCode;
        this.movieTitle = movieTitle;
        this.posterUrl = posterUrl;
        this.durationMinutes = durationMinutes;
        this.auditoriumName = auditoriumName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.seatLabels = List.copyOf(seatLabels);
        this.totalPrice = totalPrice;
        this.pricePerSeat = pricePerSeat;
        this.seatCount = seatLabels.size();
        this.status = status;
    }

    public String getConfirmationCode() { return confirmationCode; }
    public String getMovieTitle() { return movieTitle; }
    public String getPosterUrl() { return posterUrl; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getDisplayDuration() {
        int hours = durationMinutes / 60;
        int minutes = durationMinutes % 60;
        return hours == 0 ? minutes + " min" : hours + "h " + minutes + "m";
    }
    public String getAuditoriumName() { return auditoriumName; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public List<String> getSeatLabels() { return seatLabels; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public BigDecimal getPricePerSeat() { return pricePerSeat; }
    public int getSeatCount() { return seatCount; }
    public ReservationStatus getStatus() { return status; }
    public String getDisplayDate() { return startTime.format(DATE_FORMAT); }
    public String getDisplayStartTime() { return startTime.format(TIME_FORMAT); }
    public String getDisplayEndTime() { return endTime.format(TIME_FORMAT); }
}
