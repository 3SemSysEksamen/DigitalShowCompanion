package org.example.backend.model.dto.judgingDTO;

import java.time.Instant;
import java.time.LocalTime;


public record JudgingBlockDTO(
        int sortOrder,
        String dogClass,
        String gradeScale,
        Instant plannedStart,
        Instant actualStart,
        String breedName
) {}
