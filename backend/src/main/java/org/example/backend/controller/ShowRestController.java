package org.example.backend.controller;

import org.example.backend.model.dto.judgingDTO.JudgingBlockDTO;
import org.example.backend.service.showService.JudgingBlockService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/show")
@CrossOrigin
public class ShowRestController {
    private final JudgingBlockService judgingBlockService;

    public ShowRestController(JudgingBlockService judgingBlockService) {
        this.judgingBlockService = judgingBlockService;
    }

    @GetMapping("/judgingBlock/{ring_id}")
    @ResponseBody
    public List<JudgingBlockDTO> findJudgingBlockByRingId(@PathVariable int ring_id){
        return judgingBlockService.findJudgingBlocksByRingId(ring_id);
    }
}
