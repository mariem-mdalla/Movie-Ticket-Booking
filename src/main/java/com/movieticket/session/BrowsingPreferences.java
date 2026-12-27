package com.movieticket.session;

import jakarta.enterprise.context.SessionScoped;

import java.io.Serializable;
import java.time.LocalDate;

@SessionScoped
public class BrowsingPreferences implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalDate lastProgrammeDate;

    public LocalDate getLastProgrammeDate() {
        return lastProgrammeDate;
    }

    public void setLastProgrammeDate(LocalDate lastProgrammeDate) {
        this.lastProgrammeDate = lastProgrammeDate;
    }
}
