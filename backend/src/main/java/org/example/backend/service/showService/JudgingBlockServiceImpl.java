package org.example.backend.service.showService;

import org.example.backend.model.dto.judgingDTO.JudgingBlockDTO;
import org.example.backend.model.dto.judgingDTO.JudgingBlockMapper;
import org.example.backend.model.show.JudgingBlock;
import org.example.backend.repository.showRepository.JudgingBlockRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class JudgingBlockServiceImpl implements JudgingBlockService{

    private final JudgingBlockRepository judgingBlockRepository;
    private final JudgingBlockMapper judgingBlockMapper;

    public JudgingBlockServiceImpl(JudgingBlockRepository judgingBlockRepository, JudgingBlockMapper judgingBlockMapper) {
        this.judgingBlockRepository = judgingBlockRepository;
        this.judgingBlockMapper = judgingBlockMapper;
    }

    @Override
    public List<JudgingBlock> findAllJudgingBlocks() {
        return judgingBlockRepository.findAll();
    }

    @Override
    public List<JudgingBlockDTO> findJudgingBlocksByRingId(int ringId) {
       List<JudgingBlock> foundJudgingBlocks = judgingBlockRepository.findByRing_IdOrderBySortOrder(ringId);
        List<JudgingBlockDTO> result = new ArrayList<>();

       for(JudgingBlock found : foundJudgingBlocks){
           result.add(judgingBlockMapper.judgingBlockToDTO(found));
       }

       return result;

    }

}

