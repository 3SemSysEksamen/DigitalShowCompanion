package org.example.backend.model.dto.importDTO;

import java.util.List;

/**
 * Svar på et batch-import-kald (PUT /api/v1/entries og /api/v1/results).
 * Hver række i batchen tælles som præcis én af created, updated, unchanged eller errors.
 */
public record ImportSummaryDTO(
        int created,
        int updated,
        int unchanged,
        List<ImportErrorDTO> errors
) {
    /** Fejl i én række. index er rækkens plads i batchen (0-baseret). */
    public record ImportErrorDTO(int index, String message) {}
}
