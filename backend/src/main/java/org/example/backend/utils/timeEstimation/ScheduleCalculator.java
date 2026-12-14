package org.example.backend.utils.timeEstimation;

import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.example.backend.utils.timeEstimation.dto.ScheduleResult;
import org.example.backend.utils.timeEstimation.dto.ScheduledEntry;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public final class ScheduleCalculator {

    public ScheduleResult calculate(List<ScheduledEntry> ordered, Instant ringStart) { // Pass ringStart in
        List<EntryEstimate> estimates = new ArrayList<>(ordered.size());
        Duration baseline = Duration.ZERO;
        Duration drift = Duration.ZERO;

        for (ScheduledEntry e : ordered) {
            Duration estOffset = baseline.plus(drift);
            boolean judged = e.actualOffset() != null;

            if (judged) {
                drift = e.actualOffset().minus(baseline);
                estOffset = e.actualOffset();
            }

            estimates.add(new EntryEstimate(
                    e.entryId(),
                    ringStart.plus(baseline),      // absolute time
                    ringStart.plus(estOffset),     // absolute time
                    judged,
                    e.plannedDuration()));

            baseline = baseline.plus(e.plannedDuration());
        }

        return new ScheduleResult(drift, baseline.plus(drift), estimates);
    }

}