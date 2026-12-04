package org.example.backend.model.dto.ringDTO;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
public record DogEntryDTO(
        int dogId,
        String name,
        Integer catalogueNumber,
        String grade,
        List<String> awards,
        Integer classPlacement,
        boolean hasCk,
        Integer sexPlacement,
        String critique,
        LocalDateTime judgedAt,
        LocalTime plannedEntrance,
        LocalTime actualEntrance
) {}
