package org.example.backend.utils;

import org.example.backend.exceptions.ImportRowException;
import org.example.backend.exceptions.ResourceNotFoundException;
import org.example.backend.model.dto.importDTO.ImportOutcome;
import org.example.backend.model.dto.importDTO.ImportSummaryBuilder;
import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.function.Function;

/**
 * Kører en import-batch række for række, hver række i sin egen transaktion.
 * En fejl i én række rulles tilbage og rapporteres, men stopper ikke de andre rækker.
 */
public final class ImportBatchRunner {

    private static final Logger log = LoggerFactory.getLogger(ImportBatchRunner.class);

    private ImportBatchRunner() {}

    public static <T> ImportSummaryDTO run(List<T> rows, TransactionTemplate tx, Function<T, ImportOutcome> importRow) {
        ImportSummaryBuilder summary = new ImportSummaryBuilder();
        for (int i = 0; i < rows.size(); i++) {
            T row = rows.get(i);
            try {
                if (row == null) {
                    throw new ImportRowException("Rækken er tom.");
                }
                summary.add(tx.execute(status -> importRow.apply(row)));
            } catch (ImportRowException | ResourceNotFoundException e) {
                summary.error(i, e.getMessage());
            } catch (DataIntegrityViolationException e) {
                // Fx to samtidige kald, der opretter samme tilmelding
                log.warn("Import-række {} stred mod en databasebegrænsning", i, e);
                summary.error(i, "Rækken stred mod en databasebegrænsning og blev ikke gemt.");
            } catch (RuntimeException e) {
                log.error("Uventet fejl i import-række {}", i, e);
                summary.error(i, "Uventet fejl. Rækken blev ikke gemt.");
            }
        }
        return summary.build();
    }
}
