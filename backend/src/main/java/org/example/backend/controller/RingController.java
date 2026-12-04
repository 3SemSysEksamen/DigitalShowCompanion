package org.example.backend.controller;

import org.example.backend.model.dto.ringDTO.RingOverviewDTO;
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


    @GetMapping("/{ringId}/overview")
    public RingOverviewDTO getRingOverview(@PathVariable int ringId) {
        return ringService.getRingOverview(ringId);
    }
}