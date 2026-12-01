package org.example.backend.model.dto.dogDTO;

import org.example.backend.model.dto.breedDTO.BreedDTO;
import org.example.backend.model.dto.breederDTO.BreederDTO;
import org.example.backend.model.dto.fciGroupDTO.DogFCIGroupDTO;

import java.time.LocalDate;

public record DogDTO(
        String name,
        String nickName,
        LocalDate birthDate,
        String Sex,
        String color,
        Byte[] picture,
        BreedDTO breed,
        DogFCIGroupDTO fciGroup,
        BreederDTO breeder
) {}
