package org.example.backend.controller;

import org.example.backend.model.dto.fciGroupDTO.GroupViewDTO;
import org.example.backend.service.dogService.FCIGroupService;
import org.example.backend.service.dogService.FCIGroupServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalogue")
@CrossOrigin(origins = "*") // skal ændres til frontend url
public class CatalogueController {

    private final FCIGroupService fciGroupService;

    public CatalogueController(FCIGroupService fciGroupService) {
        this.fciGroupService = fciGroupService;
    }

    /** Katalog for FCI Grupper **/
    // brug denne i dropdown til dato
    @GetMapping("/groups")
    public List<GroupViewDTO> getGroupsForDay(@RequestParam("showDayId") int showDayId) {
        return fciGroupService.getCatalogueForShowDay(showDayId);
    }

    /** Katalog for Ring **/

}