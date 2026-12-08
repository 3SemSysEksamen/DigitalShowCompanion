package org.example.backend.model.dto.showDTO;

import org.example.backend.model.enums.ShowType;

import java.time.LocalDate;

public record DogShowDTO(
        int id,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        ShowType showType,
        String organisation,
        String venue
)

{ }
