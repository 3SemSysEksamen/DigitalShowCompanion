package org.example.backend.model.dto.ringDTO;
import org.example.backend.model.Staff;

import java.time.LocalDateTime;
import java.util.List;

public record RingViewDTO(
        String ringName,
        String ringLocation,
        List<Staff> judgesInRing,
        LocalDateTime plannedStart,
        List<BreedListViewDTO> breedsInRing
) {
}
