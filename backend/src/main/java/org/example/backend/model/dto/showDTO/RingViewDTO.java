package org.example.backend.model.dto.showDTO;

import java.time.LocalDate;
import java.util.List;

public record RingViewDTO(
        int showDayId,
        LocalDate showDate,
        List<RingDTO> rings


)
{}
