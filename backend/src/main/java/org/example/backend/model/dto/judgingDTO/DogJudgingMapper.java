package org.example.backend.model.dto.judgingDTO;

import org.example.backend.model.Award;
import org.example.backend.model.Judging;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class DogJudgingMapper {
    public DogJudgingDTO dogJudgingToDto(Judging judging){
        List<String> awards = new ArrayList<>();
        for(Award award: judging.getAwards()){
            awards.add(award.getAwardType().name());
        }
        return new DogJudgingDTO(
                judging.getGrade() != null ? judging.getGrade().name() : null,
                awards,
                judging.getClassPlacement(),
                judging.isHasCk(),
                judging.getSexPlacement(),
                judging.getCritique(),
                judging.getJudgedAt()
        );
    }
}
