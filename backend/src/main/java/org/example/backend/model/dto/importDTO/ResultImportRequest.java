package org.example.backend.model.dto.importDTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body til PUT /api/v1/results. Som ved tilmeldinger valideres rækkerne enkeltvis i servicen,
 * så én dårlig række ikke giver 400 for hele batchen.
 */
public record ResultImportRequest(
        @NotNull(message = "results mangler")
        @Size(max = 5000, message = "Højst 5000 resultater pr. kald")
        List<ResultImportRow> results
) {
    /**
     * Én bedømmelse. Fremvisningen findes via dogShowingId, eller via entryId, hvis tilmeldingen
     * kun har én fremvisning.
     *
     * @param grade    navnet på en Grade, fx "EXCELLENT"
     * @param judgedAt ISO-8601 med offset eller Z, fx "2026-12-05T10:17:00+01:00". Tekst (ikke
     *                 OffsetDateTime), så et ugyldigt tidspunkt kun rammer den ene række; parses
     *                 med OffsetDateTime.parse i servicen.
     * @param awards   navne på AwardType, fx ["CAC", "BIR"]. Tom/null = ingen præmier.
     * @param absent   true = hunden er ikke mødt ("IKKE MØDT"). Øvrige felter ignoreres så.
     */
    public record ResultImportRow(
            Integer dogShowingId,
            Integer entryId,
            String grade,
            String judgedAt,
            Boolean hasCk,
            Integer classPlacement,
            Integer sexPlacement,
            String critique,
            List<String> awards,
            Boolean absent
    ) {}
}
