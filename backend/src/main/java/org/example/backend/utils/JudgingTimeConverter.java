package org.example.backend.utils;

import java.time.Instant;
import java.time.OffsetDateTime;

/**
 * Omregning mellem import-API'ets tidspunkter (ISO-8601 med offset, fx "2026-12-05T10:17:00+01:00")
 * og typen på Judging.judgedAt. Ligger ét sted, så kun denne klasse skal ændres, når judgedAt
 * skifter til Instant (issue #162).
 */
public final class JudgingTimeConverter {

    private JudgingTimeConverter() {}

    /** Importens tidspunkt (med offset/Z) som det Instant, Judging.judgedAt gemmer (#162). */
    public static Instant toEntityTime(OffsetDateTime time) {
        return time.toInstant();
    }

    /** Til API-svar: vist med dansk offset, så det er let at læse for kalderen. */
    public static OffsetDateTime toApiTime(Instant time) {
        return time == null ? null : time.atZone(AppZone.ZONE).toOffsetDateTime();
    }
}
