package org.example.backend.model.dto.entryDTO;

import org.example.backend.model.dto.breederDTO.BreederDTO;
import org.example.backend.model.dto.dogShowingDTO.DogShowingDTO;
import org.example.backend.model.dto.fciGroupDTO.DogFCIGroupDTO;
import org.example.backend.model.dto.judgingDTO.JudgingDTO;

import java.time.LocalDate;
import java.util.List;

public record EntryDogDTO(
        int id,
        int entryId,
        int catalogueNumber,
        String name,
        String nickName,
        LocalDate birthDate,
        String Sex,
        String color,
        String imageUrl,
        String breed,
        String dogClass,
        DogFCIGroupDTO fciGroup,
        BreederDTO breeder,
        List<JudgingDTO> judgings,
        List<DogShowingDTO> dogShowingDTOList
) {

}
