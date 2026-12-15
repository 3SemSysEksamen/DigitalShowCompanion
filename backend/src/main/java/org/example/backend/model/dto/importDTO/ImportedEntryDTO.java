package org.example.backend.model.dto.importDTO;

import java.time.LocalDateTime;

/** En tilmelding, som den ses fra GET /api/v1/entries. */
public record ImportedEntryDTO(
        int entryId,
        int dogId,
        String dogName,
        String registrationNumber,
        int showDayId,
        String dogClass,
        Integer catalogueNumber,
        LocalDateTime registeredAt
) {}
