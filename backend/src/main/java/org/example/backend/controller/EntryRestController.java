package org.example.backend.controller;

import org.example.backend.model.FCIGroup;
import org.example.backend.model.dto.entryDTO.EntryBreedDTO;
import org.example.backend.model.dto.fciGroupDTO.GroupViewDTO;
import org.example.backend.service.dogService.FCIGroupService;
import org.example.backend.service.showService.EntryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/showday/{showDayId}")
@CrossOrigin(origins = "*")
public class EntryRestController {

    private final EntryService entryService;
    private final FCIGroupService fciGroupService;

    public EntryRestController(EntryService entryService, FCIGroupService fciGroupService) {
        this.entryService = entryService;
        this.fciGroupService = fciGroupService;
    }


    /** Katalog for FCI Grupper **/
    // brug denne i dropdown til dato

    // TODO: Bruges dette endpoint?

    @GetMapping("/group")
    public List<GroupViewDTO> getGroupsForDay(@PathVariable int showDayId) {
        return fciGroupService.getCatalogueForShowDay(showDayId);
    }


    @GetMapping("/breed/{breedId}")
    public EntryBreedDTO findEntryBreedDTOByShowDayAndBreedId(@PathVariable int showDayId, @PathVariable int breedId) {
        return entryService.getEntryBreedDTO(showDayId, breedId);
    }
}
