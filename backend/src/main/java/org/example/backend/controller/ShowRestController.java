package org.example.backend.controller;

import org.example.backend.model.dto.ShowDTO.DogShowDTO;
import org.example.backend.model.dto.ShowDTO.ShowDetailsDTO;
import org.example.backend.model.dto.entryDTO.EntryBreedDTO;
import org.example.backend.model.dto.judgingDTO.JudgingBlockDTO;
import org.example.backend.service.showService.DogShowService;
import org.example.backend.service.showService.EntryService;
import org.example.backend.service.showService.JudgingBlockService;
import org.example.backend.service.showService.ShowPageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/show")
@CrossOrigin
public class ShowRestController {
    private final JudgingBlockService judgingBlockService;
    private final EntryService entryService;
    private final DogShowService dogShowService;
    private final ShowPageService showPageService;

    public ShowRestController(JudgingBlockService judgingBlockService, EntryService entryService, DogShowService dogShowService, ShowPageService showPageService) {
        this.judgingBlockService = judgingBlockService;
        this.entryService = entryService;
        this.dogShowService = dogShowService;
        this.showPageService = showPageService;
    }

    @GetMapping("/judgingBlock/{ring_id}")
    @ResponseBody
    public List<JudgingBlockDTO> findJudgingBlockByRingId(@PathVariable int ring_id){
        return judgingBlockService.findJudgingBlocksByRingId(ring_id);
    }

    @GetMapping("showday/{showDayId}/breed/{breedId}")
    public EntryBreedDTO findEntryBreedDTOByShowDayAndBreedId(@PathVariable int showDayId, @PathVariable int breedId) {
        return entryService.getEntryBreedDTO(showDayId, breedId);
    }

    @GetMapping
    public List<DogShowDTO> findAllShows() {
        return dogShowService.findAllShows();
    }

    @GetMapping("/{id}")
    public ShowDetailsDTO getShowPage(@PathVariable int id) {
        return showPageService.getShowPage(id);
    }

}
