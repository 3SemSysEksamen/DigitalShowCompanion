package org.example.backend.utils.timeEstimation.dto;


import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;

public record EntryEstimate(
        long entryId,
        Instant baselineStart,   // ringStart + sum af tidligere plannedDurations
        Instant estimatedStart,  // baselineStart + drift (eller actualOffset hvis judged)
        boolean judged,
        Duration plannedDuration
) {}
