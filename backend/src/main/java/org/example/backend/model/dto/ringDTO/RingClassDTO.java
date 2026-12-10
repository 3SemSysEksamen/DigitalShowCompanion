package org.example.backend.model.dto.ringDTO;

import org.example.backend.model.enums.Sex;

import java.time.LocalTime;
import java.util.List;

public record RingClassDTO(
        String dogClass,
        Sex sex,
        LocalTime plannedStart,
        List<RingDogDTO> dogs
) {}