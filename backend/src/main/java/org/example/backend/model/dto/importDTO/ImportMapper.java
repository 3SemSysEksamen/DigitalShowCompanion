package org.example.backend.model.dto.importDTO;

import org.example.backend.model.Dog;
import org.example.backend.model.DogRegistrationNumber;
import org.example.backend.model.show.Entry;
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

    private String currentRegistrationNumber(Dog dog) {
        if (dog.getDogRegistrationNumbers() == null) return null;
        return dog.getDogRegistrationNumbers().stream()
                .filter(DogRegistrationNumber::isCurrent)
                .map(DogRegistrationNumber::getRegistrationNumber)
                .findFirst()
                .orElse(null);
    }
}
