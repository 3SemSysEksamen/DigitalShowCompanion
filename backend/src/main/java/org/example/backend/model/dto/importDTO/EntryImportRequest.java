package org.example.backend.model.dto.importDTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body til PUT /api/v1/entries. Rækkerne valideres enkeltvis i servicen (ikke med @Valid),
 * så én dårlig række kun giver en fejl i svaret i stedet for 400 for hele batchen.
 */
public record EntryImportRequest(
        @NotNull(message = "entries mangler")
        @Size(max = 5000, message = "Højst 5000 tilmeldinger pr. kald")
        List<EntryImportRow> entries
) {
    /**
     * Én tilmelding. Hunden findes via dogId eller registrationNumber (mindst ét af dem).
     * dogClass er navnet på en DogClass, fx "JUNIOR". Tekst i stedet for enum, så en
     * ukendt klasse kun rammer den ene række.
     */
    public record EntryImportRow(
            Integer dogId,
            String registrationNumber,
            Integer showDayId,
            String dogClass
    ) {}
}
