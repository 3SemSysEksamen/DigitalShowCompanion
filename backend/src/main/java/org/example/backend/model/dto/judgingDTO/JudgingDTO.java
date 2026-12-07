package org.example.backend.model.dto.judgingDTO;

import java.time.LocalDateTime;
import java.util.List;

public record JudgingDTO(
        String grade,
        List<String> awards,
        Integer classPlacement,
        boolean hasCk,
        Integer sexPlacement,
        String critique,
        LocalDateTime judgedAt
)
{
    public static JudgingDTO notJudged() {
        return new JudgingDTO(null, List.of(), null, false, null, null, null);
    }
}
