package org.example.backend.model.dto.importDTO;

import org.example.backend.model.Dog;
import org.example.backend.model.DogRegistrationNumber;
import org.example.backend.model.Judging;
import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Entry;
import org.example.backend.utils.JudgingTimeConverter;
import org.springframework.stereotype.Component;

/** Entities -> svar-DTO'er for import-API'et (/api/v1). */
@Component
public class ImportMapper {

    public ImportedEntryDTO toImportedEntryDTO(Entry entry) {
        Dog dog = entry.getDog();
        return new ImportedEntryDTO(
                entry.getId(),
                dog.getId(),
                dog.getName(),
                currentRegistrationNumber(dog),
                entry.getShowDay().getId(),
                entry.getDogClass() != null ? entry.getDogClass().name() : null,
                entry.getCatalogueNumber(),
                entry.getRegisteredAtDateTime());
    }

    public ImportedResultDTO toImportedResultDTO(Judging judging) {
        DogShowing showing = judging.getDogShowing();
        Entry entry = showing.getEntry();
        return new ImportedResultDTO(
                judging.getId(),
                showing.getId(),
                entry.getId(),
                entry.getDog().getId(),
                entry.getDog().getName(),
                showing.getJudgingBlock() != null && showing.getJudgingBlock().getRing() != null
                        ? showing.getJudgingBlock().getRing().getId() : null,
                judging.getJudge() != null ? judging.getJudge().getId() : null,
                judging.getGrade() != null ? judging.getGrade().name() : null,
                JudgingTimeConverter.toApiTime(judging.getJudgedAt()),
                judging.isHasCk(),
                judging.getClassPlacement(),
                judging.getSexPlacement(),
                judging.getCritique(),
                judging.getAwards().stream().map(a -> a.getAwardType().name()).sorted().toList());
    }

    private String currentRegistrationNumber(Dog dog) {
        if (dog.getDogRegistrationNumbers() == null) return null;
        return dog.getDogRegistrationNumbers().stream()
                .filter(DogRegistrationNumber::isCurrent)
                .map(DogRegistrationNumber::getRegistrationNumber)
                .findFirst()
                .orElse(null);
    }
}
