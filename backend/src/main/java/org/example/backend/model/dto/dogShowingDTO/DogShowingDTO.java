package org.example.backend.model.dto.dogShowingDTO;

import java.time.LocalTime;

/**
 * Én fremvisning i en ring. ringId og ringStart gør, at klienten kan slå hundens
 * tidsestimat op (/api/delays/{ringId}/entries) og regne det om til et klokkeslæt
 * på samme måde som ringsiden (ringStart + estimatedStart).
 */
public record DogShowingDTO(
        int ringId,
        String ringName,
        LocalTime ringStart,
        LocalTime plannedEntrance,
        LocalTime actualEntrance,
        boolean absent
) {
}
