package org.example.backend.controller;

import org.example.backend.model.dto.showDTO.ShowDayHeaderDTO;
import org.example.backend.service.showService.ShowDayService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/showday")
public class ShowDayRestController {

    private final ShowDayService showDayService;

    public ShowDayRestController(ShowDayService showDayService) {
        this.showDayService = showDayService;
    }

    @GetMapping("/{showDayId}")
    public ShowDayHeaderDTO getShowDayHeader(@PathVariable int showDayId) {
        return showDayService.getShowDayHeader(showDayId);
    }
}