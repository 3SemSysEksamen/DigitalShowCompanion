package org.example.backend.model.dto.breedDTO;

import org.example.backend.model.dto.dogDTO.DogDTO;

import java.util.List;

public record BreedDTO(
        String name,
        Byte[] picture,
        List<DogDTO> dogsInBreed
) { }
