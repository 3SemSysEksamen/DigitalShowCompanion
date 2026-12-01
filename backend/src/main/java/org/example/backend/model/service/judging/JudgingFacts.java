package org.example.backend.model.service.judging;

import org.example.backend.model.enums.DogClass;
import org.example.backend.model.enums.Grade;
import org.example.backend.model.enums.ShowType;

/**
 * Det, reglerne har brug for at vide om ÉN bedømmelse. Holdes fri af JPA-entities,
 * så enums og regler kan unit-testes uden database.
 *
 * Bygges i JudgingService ud fra Judging -> DogShowing -> Entry/JudgingBlock -> ShowDay -> DogShow.
 *
 * @param classPlacement TINYINT, 1..n. 1-4 får kort, flere Excellent-hunde placeres uden kort.
 * @param sexPlacement   TINYINT, 1..4 i BIK. null = ikke placeret i BIK.
 */
public record JudgingFacts(
        DogClass dogClass,
        Grade grade,
        boolean hasCk,
        Integer classPlacement,
        Integer sexPlacement,
        ShowType showType
) {}
