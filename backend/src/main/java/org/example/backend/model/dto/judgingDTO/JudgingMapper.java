package org.example.backend.model.dto.judgingDTO;

import org.example.backend.model.Award;
import org.example.backend.model.Judging;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
@Component
public class JudgingMapper {

    public JudgingDTO toDTO(Judging judging) {
        if (judging == null) return JudgingDTO.notJudged();
        return new JudgingDTO(
                gradeName(judging),
                awardNames(judging),
                judging.getClassPlacement(),
                judging.isHasCk(),
                judging.getSexPlacement(),
                judging.getCritique(),
                judging.getJudgedAt());
    }

    private String gradeName(Judging judging) {
        return judging.getGrade() != null ? judging.getGrade().name() : null;
    }

    private List<String> awardNames(Judging judging) {
        // awards er et HashSet: sortér efter enum-rækkefølgen, så badges står ens på ring- og raceside
        return judging.getAwards().stream()
                .map(Award::getAwardType)
                .sorted()
                .map(Enum::name)
                .toList();
    }
}