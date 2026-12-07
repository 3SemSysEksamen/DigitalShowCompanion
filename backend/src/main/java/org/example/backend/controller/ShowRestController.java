package org.example.backend.controller;

import org.example.backend.model.dto.entryDTO.EntryBreedDTO;
import org.example.backend.model.dto.judgingDTO.JudgingBlockDTO;
import org.example.backend.service.showService.EntryService;
import org.example.backend.service.showService.JudgingBlockService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/show")
@CrossOrigin
public class ShowRestController {
    private final JudgingBlockService judgingBlockService;
    private final EntryService entryService;

    public ShowRestController(JudgingBlockService judgingBlockService, EntryService entryService) {
        this.judgingBlockService = judgingBlockService;
        this.entryService = entryService;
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



}
