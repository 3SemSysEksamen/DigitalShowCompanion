package org.example.backend.model.dto.dogShowingDTO;

import java.time.LocalTime;

public record DogShowingDTO(
        String ringName,
        LocalTime plannedEntrance
) {
}
