package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.example.backend.model.dto.importDTO.ImportedResultDTO;
import org.example.backend.model.dto.importDTO.ResultImportRequest;
import org.example.backend.service.resultService.JudgingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Import-API for resultater/bedømmelser (issue #170). Kræver X-API-Key, se SecurityConfig.
 * PUT er idempotent: samme fil kan sendes flere gange.
 */
@RestController
@RequestMapping("/api/v1/results")
public class ExternalResultController {
    private final JudgingService judgingService;

    public ExternalResultController(JudgingService judgingService) {
        this.judgingService = judgingService;
    }

    @PutMapping
    public ImportSummaryDTO importResults(@Valid @RequestBody ResultImportRequest request) {
        return judgingService.importResults(request.results());
    }

    @GetMapping
    public List<ImportedResultDTO> findResults(@RequestParam int showDayId) {
        return judgingService.findImportedResults(showDayId);
    }

    /** Nulstiller bedømmelsen for én fremvisning, fx efter en demo. */
    @DeleteMapping("/{dogShowingId}")
    public ResponseEntity<Void> deleteResult(@PathVariable int dogShowingId) {
        judgingService.deleteResult(dogShowingId);
        return ResponseEntity.noContent().build();
    }
}
