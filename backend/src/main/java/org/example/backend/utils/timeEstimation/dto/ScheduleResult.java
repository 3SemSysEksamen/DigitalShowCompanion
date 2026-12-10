package org.example.backend.utils.timeEstimation.dto;


import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public record ScheduleResult(
        Duration totalDrift,
        Duration estimatedTotalDuration,
        List<EntryEstimate> entries
) {}