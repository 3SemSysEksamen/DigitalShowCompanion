package org.example.backend.controller;

import org.example.backend.service.timeEstimationService.TimeEstimationService;
import org.example.backend.utils.timeEstimation.dto.EntryEstimate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/delays/{ringId}")
public class TimeEstimationController {
    private final TimeEstimationService timeEstimationService;

    public TimeEstimationController(TimeEstimationService timeEstimationService) {
        this.timeEstimationService = timeEstimationService;
    }

    @GetMapping("/ring")
    public Duration getRingDelay(@PathVariable int ringId){
        return timeEstimationService.findDelayForRing(ringId);
    }

    @GetMapping("/entries")
    public List<EntryEstimate> getEntryEstimates(@PathVariable int ringId){
        return timeEstimationService.findEntryEstimates(ringId);
    }
}
