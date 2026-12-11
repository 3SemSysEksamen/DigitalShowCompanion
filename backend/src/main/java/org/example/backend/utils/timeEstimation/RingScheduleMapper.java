package org.example.backend.utils.timeEstimation;


import org.example.backend.model.Judging;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.example.backend.utils.timeEstimation.dto.ConstantDuration;
import org.example.backend.utils.timeEstimation.dto.ScheduleResult;
import org.example.backend.utils.timeEstimation.dto.ScheduledEntry;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
public class RingScheduleMapper {
    private final ScheduleCalculator calculator;
    private final DogDurationPolicy policy;

    public RingScheduleMapper(ScheduleCalculator calculator, DogDurationPolicy policy) {
        this.calculator = calculator;
        this.policy = policy;
    }

    public Optional<ScheduleResult> calculateForRing(Ring ring, List<DogShowing> showings) {
        return ringStart(ring).map(start -> {
            List<ScheduledEntry> inputs = orderShowings(ring, showings).stream()
                    .map(s -> toScheduledEntry(s, start))
                    .toList();
            return calculator.calculate(inputs);
        });
    }
    private Optional<LocalDateTime> ringStart(Ring ring) {
        return ring.getJudgingBlocks().stream()
                .map(JudgingBlock::getPlannedStart)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .map(t -> LocalDateTime.of(ring.getShowDay().getShowDate(), t));
    }

    /** Slået sammen Ring → blocks (efter sortOrder) → showings (efter catalogueNumber). */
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

    private ScheduledEntry toScheduledEntry(DogShowing showing, LocalDateTime ringStart) {
        Judging judging = showing.getJudging();
        Duration actualOffset = (judging != null && judging.getJudgedAt() != null)
                ? Duration.between(ringStart, judging.getJudgedAt())
                : null;

        // Probe: policy vil have entryId, men interface
        // kræver ScheduledEntry. Duration.ZERO er en placeholder.
        ScheduledEntry probe = new ScheduledEntry(
                showing.getEntry().getId(), actualOffset, Duration.ZERO);

        Duration planned = policy.plannedDurationFor(probe);

        return new ScheduledEntry(showing.getEntry().getId(), actualOffset, planned);
    }
}