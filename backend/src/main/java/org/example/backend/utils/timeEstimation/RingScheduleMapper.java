package org.example.backend.utils.timeEstimation;


import org.example.backend.model.Judging;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.example.backend.utils.AppZone;
import org.example.backend.utils.timeEstimation.dto.ConstantDuration;
import org.example.backend.utils.timeEstimation.dto.ScheduleResult;
import org.example.backend.utils.timeEstimation.dto.ScheduledEntry;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Component
public class RingScheduleMapper {
    private final ScheduleCalculator calculator;
    private final DogDurationPolicy policy;

    public RingScheduleMapper(ScheduleCalculator calculator, DogDurationPolicy policy) {
        this.calculator = calculator;
        this.policy = policy;
    }

    public Optional<ScheduleResult> calculateForRing(Ring ring, List<DogShowing> showings) {
        return ringStart(ring).map(start ->
                calculator.calculate(toScheduledEntries(orderShowings(ring, showings), start)));
    }

    /** Ringens start = tidligste planlagte blokstart på dagen (tom, hvis ingen blok har en starttid). */
    public Optional<LocalDateTime> ringStart(Ring ring) {
        return ring.getJudgingBlocks().stream()
                .map(JudgingBlock::getPlannedStart)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .map(t -> LocalDateTime.of(ring.getShowDay().getShowDate(), t));
    }

    /**
     * Slået sammen Ring → blocks (efter sortOrder) → showings (efter catalogueNumber).
     */
    private List<DogShowing> orderShowings(Ring ring, List<DogShowing> showings) {
        return showings.stream()
                .sorted(Comparator
                        .comparingInt((DogShowing s) -> s.getJudgingBlock().getSortOrder())
                        .thenComparingInt(s -> {
                            Integer n = s.getEntry().getCatalogueNumber();
                            return n != null ? n : Integer.MAX_VALUE;
                        }))
                .toList();
    }

    private ScheduledEntry toScheduledEntry(DogShowing showing, LocalDateTime ringStart, Duration fallbackOffset) {
        long entryId = showing.getEntry().getId();
        Duration plannedOffset = plannedOffset(showing, ringStart, fallbackOffset);
        Duration actualOffset = actualOffset(showing, ringStart);

        // Probe: policy vil have entryId, men interface
        // kræver ScheduledEntry. Duration.ZERO er en placeholder.
        ScheduledEntry probe = new ScheduledEntry(entryId, plannedOffset, actualOffset, Duration.ZERO);
        return new ScheduledEntry(entryId, plannedOffset, actualOffset, policy.plannedDurationFor(probe));
    }

    private List<ScheduledEntry> toScheduledEntries(List<DogShowing> ordered, LocalDateTime ringStart) {
        List<ScheduledEntry> result = new ArrayList<>();
        Duration previousEnd = Duration.ZERO;
        for (DogShowing showing : ordered) {
            ScheduledEntry entry = toScheduledEntry(showing, ringStart, previousEnd);
            result.add(entry);
            previousEnd = entry.plannedOffset().plus(entry.plannedDuration());
        }
        return result;
    }

    private Duration plannedOffset(DogShowing showing, LocalDateTime ringStart, Duration fallback) {
        LocalTime planned = showing.getPlannedEntrance();
        return planned != null ? Duration.between(ringStart.toLocalTime(), planned) : fallback;
    }


    private Duration actualOffset(DogShowing showing, LocalDateTime ringStart) {
        if (showing.getActualEntrance() != null) {
            return Duration.between(ringStart.toLocalTime(), showing.getActualEntrance());
        }
        Judging judging = showing.getJudging();
        if (judging != null && judging.getJudgedAt() != null) {
            // judgedAt er et Instant (UTC), ringens start er lokal dansk tid -> sammenlign som Instant
            return Duration.between(AppZone.toInstant(ringStart), judging.getJudgedAt());
        }
        return null;
    }

}
