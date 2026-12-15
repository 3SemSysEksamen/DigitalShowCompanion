package org.example.backend.model.dto.importDTO;

import java.time.OffsetDateTime;
import java.util.List;

/** En bedømmelse, som den ses fra GET /api/v1/results. */
public record ImportedResultDTO(
        int judgingId,
        int dogShowingId,
        int entryId,
        int dogId,
        String dogName,
        Integer ringId,
        Integer judgeStaffAssignmentId,
        String grade,
        OffsetDateTime judgedAt,
        boolean hasCk,
        Integer classPlacement,
        Integer sexPlacement,
        String critique,
        List<String> awards
) {}
