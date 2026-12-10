package org.example.backend.controller;

import org.example.backend.model.dto.entryDTO.EntryBreedDTO;
import org.example.backend.service.showService.EntryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/showday/{showDayId}")
public class EntryRestController {

    private final EntryService entryService;

    public EntryRestController(EntryService entryService) {
        this.entryService = entryService;
    }

    @GetMapping("/breed/{breedId}")
    public EntryBreedDTO findEntryBreedDTOByShowDayAndBreedId(@PathVariable int showDayId, @PathVariable int breedId) {
        return entryService.getEntryBreedDTO(showDayId, breedId);
    }
}
