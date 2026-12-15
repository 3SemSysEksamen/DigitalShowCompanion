package org.example.backend.utils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/**
 * Den ene tidszone appen regner i (#162).
 * <p>
 * Tidsstempler (fx {@code Judging.judgedAt}) gemmes som {@link Instant} i UTC, mens planen
 * (plannedStart, plannedEntrance, actualEntrance) er lokale klokkeslæt uden zone. Skal de to
 * sammenlignes, laves den lokale tid om til et Instant via denne zone, så sommer-/vintertid
 * håndteres ét sted.
 */
public final class AppZone {

    public static final ZoneId ZONE = ZoneId.of("Europe/Copenhagen");

    private AppZone() {
    }

    /** Dato + lokalt klokkeslæt (dansk tid) som et Instant. */
    public static Instant toInstant(LocalDate date, LocalTime time) {
        return toInstant(LocalDateTime.of(date, time));
    }

    /** Lokal dansk tid som et Instant. */
    public static Instant toInstant(LocalDateTime localDateTime) {
        return localDateTime.atZone(ZONE).toInstant();
    }
}
