package org.example.backend.model.dto.judgingDTO;

import java.time.LocalDateTime;
import java.util.List;

public record DogJudgingDTO(
        String grade,
        List<String> awards,
        Integer classPlacement,
        boolean hasCk,
        Integer sexPlacement,
        String critique,
        LocalDateTime judgedAt
) {}
