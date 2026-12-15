package org.example.backend.service.showService;

import org.example.backend.model.dto.entryDTO.EntryBreedDTO;
import org.example.backend.model.dto.importDTO.EntryImportRequest.EntryImportRow;
import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.example.backend.model.dto.importDTO.ImportedEntryDTO;
import org.example.backend.model.show.Entry;

import java.util.List;

public interface EntryService {
    List<Entry> findByShowDayIdAndBreedId(int showDayId, int breedId);
    EntryBreedDTO getEntryBreedDTO(int showDayId, int breedId);

    /**
     * Importerer tilmeldinger fra et eksternt system (upsert på hund + udstillingsdag).
     * Hver række gemmes for sig; ugyldige rækker rapporteres i svaret.
     */
    ImportSummaryDTO importEntries(List<EntryImportRow> rows);

    /** Alle tilmeldinger på en udstillingsdag, til GET /api/v1/entries. */
    List<ImportedEntryDTO> findImportedEntries(int showDayId);
}
