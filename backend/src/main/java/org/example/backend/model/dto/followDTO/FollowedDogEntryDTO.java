package org.example.backend.model.dto.followDTO;

import java.time.LocalDate;
import java.util.List;

public record FollowedDogEntryDTO(
        LocalDate showDate,
        Integer catalogueNumber,
        String dogClass,
        String ringName,
        boolean judged,
        List<String> awards

)

{}
