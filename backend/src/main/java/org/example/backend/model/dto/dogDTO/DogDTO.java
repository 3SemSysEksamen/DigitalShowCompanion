package org.example.backend.model.dto.dogDTO;

import org.example.backend.model.dto.breederDTO.BreederDTO;
import org.example.backend.model.dto.dogShowingDTO.DogShowingDTO;
import org.example.backend.model.dto.fciGroupDTO.DogFCIGroupDTO;
import org.example.backend.model.dto.judgingDTO.JudgingDTO;

import java.time.LocalDate;
import java.util.List;

public record DogDTO(
        int id,
        String name,
        String nickname,
        LocalDate birthDate,
        String Sex,
        String color,
        String imageUrl,
        String breed,
        DogFCIGroupDTO fciGroup,
        BreederDTO breeder,
        List<JudgingDTO> judgings,
        List<DogShowingDTO> dogShowingDTOList
) {}
