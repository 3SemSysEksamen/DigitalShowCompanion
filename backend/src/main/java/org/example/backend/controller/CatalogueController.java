package org.example.backend.controller;

import org.example.backend.model.dto.fciGroupDTO.GroupViewDTO;
import org.example.backend.model.dto.showDTO.RingViewDTO;
import org.example.backend.service.dogService.FCIGroupServiceImpl;
import org.example.backend.service.showService.RingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalogue")
@CrossOrigin(origins = "*") // skal ændres til frontend url
public class CatalogueController {

    private final FCIGroupServiceImpl fciGroupService;
    private final RingService ringService;

    public CatalogueController(FCIGroupServiceImpl fciGroupService, RingService ringService) {
        this.fciGroupService = fciGroupService;
        this.ringService = ringService;
    }

    // brug denne i dropdown til dato
    @GetMapping("/groups")
    public List<GroupViewDTO> getGroupsForDay(@RequestParam("showDayId") int showDayId) {
        return fciGroupService.getCatalogueForShowDay(showDayId);
    }

    @GetMapping("/show-day/{showDayId}/ring-view")
    public RingViewDTO getRingViewByShowDayId(@PathVariable int showDayId) {

        return ringService.findRingViewByShowDayId(showDayId);
    }

}