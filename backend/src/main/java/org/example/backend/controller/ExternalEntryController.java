package org.example.backend.controller;

import jakarta.validation.Valid;
import org.example.backend.model.dto.importDTO.EntryImportRequest;
import org.example.backend.model.dto.importDTO.ImportSummaryDTO;
import org.example.backend.model.dto.importDTO.ImportedEntryDTO;
import org.example.backend.service.showService.EntryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Import-API for tilmeldinger (issue #170). Kræver X-API-Key, se SecurityConfig.
 * PUT er idempotent: samme fil kan sendes flere gange uden dubletter.
 */
@RestController
@RequestMapping("/api/v1/entries")
public class ExternalEntryController {
    private final EntryService entryService;

    public ExternalEntryController(EntryService entryService) {
        this.entryService = entryService;
    }

    @PutMapping
    public ImportSummaryDTO importEntries(@Valid @RequestBody EntryImportRequest request) {
        return entryService.importEntries(request.entries());
    }

    @GetMapping
    public List<ImportedEntryDTO> findEntries(@RequestParam int showDayId) {
        return entryService.findImportedEntries(showDayId);
    }
}
