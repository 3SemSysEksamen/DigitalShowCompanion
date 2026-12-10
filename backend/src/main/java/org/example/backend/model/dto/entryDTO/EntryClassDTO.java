package org.example.backend.model.dto.entryDTO;

import org.example.backend.model.dto.ringDTO.RingDogDTO;
import org.example.backend.model.enums.Sex;

import java.time.LocalTime;
import java.util.List;

public record EntryClassDTO(
        String dogClass,
        Sex sex,
        List<EntryDogDTO> dogs
) {
}
