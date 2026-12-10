package org.example.backend.utils.timeEstimation;

import org.example.backend.utils.timeEstimation.dto.ConstantDuration;
import org.example.backend.utils.timeEstimation.dto.ScheduledEntry;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public interface DogDurationPolicy {
    Duration plannedDurationFor(ScheduledEntry entry);

}