package org.example.backend.model.dto.myPageDTO;

import org.example.backend.model.dto.judgingDTO.JudgingDTO;

import java.time.LocalTime;

/**
 * Én fulgt hunds status på dagens udstilling ("Min side" → "I dag", #165).
 * Felterne om køen er null, når hunden er bedømt, eller ringen ikke har en tidsplan.
 */
public record TodayDogDTO(
        int dogId,
        String dogName,
        String breed,
        int showDayId,
        String showName,
        Integer ringId,
        String ringName,
        Integer catalogueNumber,
        String dogClass,
        boolean judged,
        Integer currentCatalogueNumber,
        String currentDogName,
        Integer dogsAhead,
        Long waitMinutes,
        LocalTime estimatedStart,
        JudgingDTO result
) {}
