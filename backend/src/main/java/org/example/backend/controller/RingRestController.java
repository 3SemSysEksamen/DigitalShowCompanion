package org.example.backend.controller;

import org.example.backend.model.dto.ringDTO.RingDetailsDTO;
import org.example.backend.model.dto.ringDTO.RingListDTO;
import org.example.backend.service.showService.RingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/showday/{showDayId}/ring")
@CrossOrigin(origins = "*") // TODO: skal ændres til frontend origin
public class RingRestController {

    private final RingService ringService;

    public RingRestController(RingService ringService) {
        this.ringService = ringService;
    }



    @GetMapping("/{ringId}")
    public RingDetailsDTO getRingDetails(@PathVariable int ringId) {
        return ringService.getRingDetails(ringId);
    }
    
    @GetMapping()
    public RingListDTO getRingListByShowDayId(@PathVariable int showDayId) {

        return ringService.getRingList(showDayId);
    }
}