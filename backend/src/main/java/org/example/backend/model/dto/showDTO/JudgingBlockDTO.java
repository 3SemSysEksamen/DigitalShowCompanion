package org.example.backend.model.dto.showDTO;

import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.GradeScale;
import java.time.LocalTime;


public record JudgingBlockDTO(
        int sortOrder,
        DogClass dogClass,
        GradeScale gradeScale,
        LocalTime plannedStart,
        LocalTime actualStart,
        String breedName
) {}
