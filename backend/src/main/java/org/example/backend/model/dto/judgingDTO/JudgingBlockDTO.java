package org.example.backend.model.dto.judgingDTO;

import java.time.LocalTime;
import java.time.LocalTime;


public record JudgingBlockDTO(
        int sortOrder,
        String dogClass,
        String gradeScale,
        LocalTime plannedStart,
        LocalTime actualStart,
        String breedName
) {}
