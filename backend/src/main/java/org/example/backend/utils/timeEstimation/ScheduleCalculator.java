package org.example.backend.utils.timeEstimation;

import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.example.backend.utils.timeEstimation.dto.ScheduleResult;
import org.example.backend.utils.timeEstimation.dto.ScheduledEntry;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component
public final class ScheduleCalculator {

    public ScheduleResult calculate(List<ScheduledEntry> ordered) {
        List<EntryEstimate> estimates = new ArrayList<>(ordered.size());
        Duration baseline = Duration.ZERO;
        Duration drift = Duration.ZERO;

        for (ScheduledEntry e : ordered) {
            // estimated judgedAt = ideal (baseline) + current lag
            Duration estStart = baseline.plus(drift);
            boolean judged = e.actualOffset() != null;

            if (judged) {
                // "lag" = der hvor hunden faktisk landede kontra vores ideelle tid
                drift = e.actualOffset().minus(baseline);
                estStart = e.actualOffset();     // actual, not estimate
            }

            estimates.add(new EntryEstimate(
                    e.entryId(), baseline, estStart, judged, e.plannedDuration()));

            baseline = baseline.plus(e.plannedDuration());
        }

        return new ScheduleResult(drift, baseline.plus(drift), estimates);
    }
}