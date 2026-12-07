package org.example.backend.service.showService;

import org.example.backend.model.dto.judgingDTO.JudgingBlockDTO;
import org.example.backend.model.show.JudgingBlock;

import java.util.List;

public interface JudgingBlockService {

    List<JudgingBlock> findAllJudgingBlocks();
    List<JudgingBlockDTO> findJudgingBlocksByRingId(int ringId);
}
