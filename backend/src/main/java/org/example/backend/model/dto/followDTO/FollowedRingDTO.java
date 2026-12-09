package org.example.backend.model.dto.followDTO;

import java.time.LocalDate;

public record FollowedRingDTO(
        int id,
        String ringName,
        LocalDate date
) {}