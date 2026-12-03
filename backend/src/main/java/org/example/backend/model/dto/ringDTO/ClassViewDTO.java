package org.example.backend.model.dto.ringDTO;

import org.example.backend.model.enums.Sex;

import java.time.LocalTime;
import java.util.List;

public record ClassViewDTO(
        String className,
        LocalTime plannedStart,
        Sex sex,
        List<DogEntryDTO> dogs
) { }
