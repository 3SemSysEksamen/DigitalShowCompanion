package org.example.backend.model.dto.ringDTO;

import java.time.LocalDateTime;
import java.util.List;

public record DogEntryDTO(
        String name,
        Integer catalogueNumber,

        String grade,
        List<String> awards,
        Integer classPlacement,
        boolean hasCk,
        Integer sexPlacement,
        String critique,

        LocalDateTime plannedEntrance,
        LocalDateTime actualEntrance
) {}
