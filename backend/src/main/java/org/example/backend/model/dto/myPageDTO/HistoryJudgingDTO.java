package org.example.backend.model.dto.myPageDTO;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Én tidligere bedømmelse. Felterne matcher det, frontendens DogHistory viser. */
public record HistoryJudgingDTO(
        int showDayId,
        String showName,
        LocalDate showDate,
        String ringName,
        String judgeName,
        String grade,
        List<String> awards,
        Integer classPlacement,
        boolean hasCk,
        String critique,
        Instant judgedAt
) {}
