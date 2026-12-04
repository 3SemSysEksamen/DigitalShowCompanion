package org.example.backend.model.dto.showDTO;

import java.time.LocalTime;
import java.util.List;

public record RingDTO(
        int ringId,
        String ringName,
        String location,
        LocalTime plannedStart,
        List<String> breedNames
)
{}
