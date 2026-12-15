package org.example.backend.service.resultService;

import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.example.backend.model.dto.importDTO.ImportedResultDTO;
import org.example.backend.model.dto.importDTO.ResultImportRequest.ResultImportRow;

import java.util.List;

public interface JudgingService {

    /**
     * Importerer bedømmelser fra et eksternt system (upsert pr. fremvisning).
     * Hver række gemmes for sig; ugyldige rækker rapporteres i svaret.
     */
    ImportSummaryDTO importResults(List<ResultImportRow> rows);

    /** Alle bedømmelser på en udstillingsdag, til GET /api/v1/results. */
    List<ImportedResultDTO> findImportedResults(int showDayId);

    /** Sletter bedømmelsen for én fremvisning (nulstilling af en demo). */
    void deleteResult(int dogShowingId);
}
