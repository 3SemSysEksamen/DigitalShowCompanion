package org.example.backend.utils.timeEstimation;

import org.example.backend.utils.timeEstimation.dto.ConstantDuration;
import org.example.backend.utils.timeEstimation.dto.ScheduledEntry;

import java.time.Duration;

public interface DogDurationPolicy {
    Duration plannedDurationFor(ScheduledEntry entry);

}