package org.example.backend.model.dto.entryDTO;

import org.example.backend.model.dto.dogDTO.DogDTO;

import java.util.List;

public record EntryBreedDTO(
        String name,
        String imageUrl,
        String description,
        String link,
        List<EntryClassDTO> classesInBreed
) {

}
