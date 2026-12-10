package org.example.backend.model.dto.judgingDTO;

import org.example.backend.model.show.JudgingBlock;
import org.springframework.stereotype.Component;

@Component
public class JudgingBlockMapper {
    public JudgingBlockDTO judgingBlockToDTO(JudgingBlock judgingBlock) {
        return new JudgingBlockDTO(
                judgingBlock.getSortOrder(),
                judgingBlock.getDogClass().name(),
                judgingBlock.getGradeScale().name(),
                judgingBlock.getPlannedStart(),
                judgingBlock.getActualStart(),
                judgingBlock.getBreed().getName()
        );
    }
}

