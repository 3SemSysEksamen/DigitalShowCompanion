package org.example.backend.utils.timeEstimation.dto;

import org.example.backend.utils.timeEstimation.DogDurationPolicy;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.time.Duration;

public record ConstantDuration(Duration perDog) implements DogDurationPolicy {

    @Override
    public Duration plannedDurationFor(ScheduledEntry entry) {
        return perDog;
    }
}