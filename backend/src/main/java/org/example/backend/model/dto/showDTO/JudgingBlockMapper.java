package org.example.backend.model.dto.showDTO;

import org.example.backend.model.show.JudgingBlock;
import org.springframework.stereotype.Component;

@Component
public class JudgingBlockMapper {
    public JudgingBlockDTO toDTO(JudgingBlock judgingBlock) {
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
}
