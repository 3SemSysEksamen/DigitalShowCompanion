package org.example.backend.model.dto.importDTO;

import java.util.ArrayList;
import java.util.List;

/** Tæller rækkernes udfald op, mens en batch importeres. */
public class ImportSummaryBuilder {
    private int created;
    private int updated;
    private int unchanged;
    private final List<ImportSummaryDTO.ImportErrorDTO> errors = new ArrayList<>();

    public void add(ImportOutcome outcome) {
        switch (outcome) {
            case CREATED -> created++;
            case UPDATED -> updated++;
            case UNCHANGED -> unchanged++;
        }
    }

    public void error(int index, String message) {
        errors.add(new ImportSummaryDTO.ImportErrorDTO(index, message));
    }

    public ImportSummaryDTO build() {
        return new ImportSummaryDTO(created, updated, unchanged, List.copyOf(errors));
    }
}
