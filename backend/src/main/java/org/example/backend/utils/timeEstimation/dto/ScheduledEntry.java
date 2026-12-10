package org.example.backend.utils.timeEstimation.dto;

import java.time.Duration;
import java.time.LocalDateTime;

public record ScheduledEntry(
        long entryId,
        Duration actualOffset,       // nullable — null = not judged yet
        Duration plannedDuration     // non-null — always resolved by the mapper
) {}