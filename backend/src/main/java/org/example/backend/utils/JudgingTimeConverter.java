package org.example.backend.utils;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Omregning mellem import-API'ets tidspunkter (ISO-8601 med offset, fx "2026-12-05T10:17:00+01:00")
 * og typen på Judging.judgedAt. Ligger ét sted, så kun denne klasse skal ændres, når judgedAt
 * skifter til Instant (issue #162).
 */
public final class JudgingTimeConverter {

    /** Fælles zone for udstillingerne. Lokale tider i databasen er dansk tid. */
    public static final ZoneId ZONE = ZoneId.of("Europe/Copenhagen");

    private JudgingTimeConverter() {}

    public static LocalDateTime toEntityTime(OffsetDateTime time) {
        return time.atZoneSameInstant(ZONE).toLocalDateTime();
    }

    public static OffsetDateTime toApiTime(LocalDateTime time) {
        return time == null ? null : time.atZone(ZONE).toOffsetDateTime();
    }
}
