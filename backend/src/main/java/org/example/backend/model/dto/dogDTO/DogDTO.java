package org.example.backend.model.dto.dogDTO;

import org.example.backend.model.dto.breedDTO.BreedDTO;
import org.example.backend.model.dto.breederDTO.BreederDTO;
import org.example.backend.model.dto.dogShowingDTO.DogShowingDTO;
import org.example.backend.model.dto.fciGroupDTO.DogFCIGroupDTO;
import org.example.backend.model.dto.judgingDTO.DogJudgingDTO;

import java.time.LocalDate;
import java.util.List;

public record DogDTO(
        int id,
        String name,
        String nickName,
        LocalDate birthDate,
        String Sex,
        String color,
        byte[] picture,
        String breed,
        DogFCIGroupDTO fciGroup,
        BreederDTO breeder,
        List<DogJudgingDTO> judgings,
        List<DogShowingDTO> dogShowingDTOList
) {}
