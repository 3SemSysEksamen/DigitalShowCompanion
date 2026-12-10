package org.example.backend.controller;

import org.example.backend.model.dto.ringDTO.RingDetailsDTO;
import org.example.backend.model.dto.ringDTO.RingListDTO;
import org.example.backend.service.showService.RingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ring")
@CrossOrigin(origins = "*") // TODO: skal ændres til frontend origin
public class RingController {

    private final RingService ringService;

    public RingController(RingService ringService) {
        this.ringService = ringService;
    }



    @GetMapping("/rings/{ringId}")
    public RingDetailsDTO getRingDetails(@PathVariable int ringId) {
        return ringService.getRingDetails(ringId);
    }

    /** Katalog for Ring **/
    @GetMapping("/ring-list")
    public RingListDTO getRingListByShowDayId(@PathVariable int showDayId) {

        return ringService.getRingList(showDayId);
    }

}