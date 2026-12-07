package org.example.backend.controller;

import org.example.backend.model.dto.fciGroupDTO.GroupViewDTO;
import org.example.backend.model.dto.ringDTO.BreedListViewDTO;
import org.example.backend.model.dto.showDTO.RingViewDTO;
import org.example.backend.service.dogService.BreedService;
import org.example.backend.service.dogService.FCIGroupService;
import org.example.backend.service.showService.RingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalogue")
@CrossOrigin(origins = "*") // skal ændres til frontend url
public class CatalogueController {

    private final RingService ringService;
    private final FCIGroupService fciGroupService;
    private final BreedService breedService;


    public CatalogueController(FCIGroupService fciGroupService, RingService ringService, BreedService breedService) {
        this.fciGroupService = fciGroupService;
        this.ringService = ringService;
        this.breedService = breedService;
    }

    /** Katalog for FCI Grupper **/
    // brug denne i dropdown til dato
    @GetMapping("/groups")
    public List<GroupViewDTO> getGroupsForDay(@RequestParam("showDayId") int showDayId) {
        return fciGroupService.getCatalogueForShowDay(showDayId);
    }

//    /** Katalog for hunde i en enkelt race **/
//    // brug denne i dropdown til dato
//    @GetMapping("/breed")
//    public List<BreedListViewDTO> getDogsByBreed(@RequestParam("breedId") int breedId, @RequestParam("showDayId") int showDayId) {
//        return breedService.findClassesByBreedAndShowDay(breedId, showDayId);
//    }

    /** Katalog for Ring **/
    @GetMapping("/show-day/{showDayId}/ring-view")
    public RingViewDTO getRingViewByShowDayId(@PathVariable int showDayId) {

        return ringService.findRingViewByShowDayId(showDayId);
    }

}