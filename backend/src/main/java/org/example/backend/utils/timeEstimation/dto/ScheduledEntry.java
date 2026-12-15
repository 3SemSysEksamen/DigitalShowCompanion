package org.example.backend.utils.timeEstimation.dto;

import java.time.Duration;

public record ScheduledEntry(
        long entryId,
        Duration plannedOffset,      // plannedEntrance minus ring start
        Duration actualOffset,       // null = ikke bedømt endnu
        Duration plannedDuration
) {}