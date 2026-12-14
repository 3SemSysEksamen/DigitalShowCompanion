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
        Duration drift = Duration.ZERO;
        Duration plannedEnd = Duration.ZERO;

        for (ScheduledEntry e : ordered) {
            boolean judged = e.actualOffset() != null;
            if (judged) {
                drift = e.actualOffset().minus(e.plannedOffset());   // how late/early the last dog actually was
            }
            Duration estimatedStart = judged ? e.actualOffset() : e.plannedOffset().plus(drift);

            estimates.add(new EntryEstimate(
                    e.entryId(), e.plannedOffset(), estimatedStart, judged, e.plannedDuration()));
            plannedEnd = e.plannedOffset().plus(e.plannedDuration());
        }
        return new ScheduleResult(drift, plannedEnd.plus(drift), estimates);
    }
}