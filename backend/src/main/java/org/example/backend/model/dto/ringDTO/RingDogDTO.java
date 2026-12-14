package org.example.backend.model.dto.ringDTO;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import org.example.backend.model.dto.judgingDTO.JudgingDTO;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
public record RingDogDTO(
        int dogId,
        int entryId,
        String name,
        Integer catalogueNumber,
        LocalTime plannedEntrance,
        LocalTime actualEntrance,
        boolean absent,                
        @JsonUnwrapped JudgingDTO judging
) {}