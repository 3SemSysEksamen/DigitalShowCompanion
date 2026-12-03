package org.example.backend.model.dto.ringDTO;

import org.example.backend.model.enums.Sex;

import java.time.LocalDateTime;
import java.util.List;

public record ClassViewDTO(
        String className,
        LocalDateTime plannedStart,
        Sex sex,
        List<DogEntryDTO> dogs
) { }
