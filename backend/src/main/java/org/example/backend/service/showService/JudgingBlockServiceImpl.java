package org.example.backend.service.showService;

import org.example.backend.model.Breed;
import org.example.backend.model.dto.showDTO.JudgingBlockDTO;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.repository.dogRepository.BreedRepository;
import org.example.backend.repository.showRepository.JudgingBlockRepository;

import java.util.List;

public class JudgingBlockServiceImpl implements JudgingBlockService{

    private final JudgingBlockRepository judgingBlockRepository;

    public JudgingBlockServiceImpl(JudgingBlockRepository judgingBlockRepository) {
        this.judgingBlockRepository = judgingBlockRepository;
    }

    @Override
    public List<JudgingBlock> findAllJudgingBlocks() {
        return judgingBlockRepository.findAll();
    }

    @Override
    public List<JudgingBlockDTO> findJudgingBlocksByRingId(int ringId) {
        return judgingBlockRepository.findByRingId(ringId);

    }

}

