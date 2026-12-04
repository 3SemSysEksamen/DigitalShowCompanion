package org.example.backend.model.dto.ringDTO;
import org.example.backend.model.Staff;
import org.example.backend.model.dto.staff.JudgeDTO;

import java.time.LocalTime;
import java.util.List;

public record RingOverviewDTO(
        String ringName,
        String ringLocation,
        List<JudgeDTO> judgesInRing,
        LocalTime plannedStart,
        List<BreedListViewDTO> breedsInRing
) {}
