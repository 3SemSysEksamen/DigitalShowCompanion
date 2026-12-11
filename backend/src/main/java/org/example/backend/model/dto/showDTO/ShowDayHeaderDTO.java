package org.example.backend.model.dto.showDTO;

import java.time.LocalDate;

public record ShowDayHeaderDTO(
        int showDayId,
        int showId,
        String showName,
        LocalDate date
) { }