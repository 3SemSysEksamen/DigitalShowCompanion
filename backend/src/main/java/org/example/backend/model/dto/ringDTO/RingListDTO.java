package org.example.backend.model.dto.ringDTO;

import java.time.LocalDate;
import java.util.List;

public record RingListDTO(
        int showDayId,
        LocalDate showDate,
        List<RingListItemDTO> rings


)
{}
