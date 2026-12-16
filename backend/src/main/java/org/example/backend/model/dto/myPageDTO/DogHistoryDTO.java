package org.example.backend.model.dto.myPageDTO;

import java.util.List;

/** En fulgt hund med dens bedømmelser fra tidligere udstillingsdage ("Min side" → "Historik"). */
public record DogHistoryDTO(
        int dogId,
        String dogName,
        String breed,
        List<HistoryJudgingDTO> judgings
) {}
