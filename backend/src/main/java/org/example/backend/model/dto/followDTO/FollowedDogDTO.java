package org.example.backend.model.dto.followDTO;

import org.example.backend.model.dto.breederDTO.BreederDTO;
import org.example.backend.model.dto.dogShowingDTO.DogShowingDTO;
import org.example.backend.model.dto.fciGroupDTO.DogFCIGroupDTO;
import org.example.backend.model.dto.judgingDTO.DogJudgingDTO;

import java.time.LocalDate;
import java.util.List;

public record FollowedDogDTO (
        int id,
        String name,
        String nickname,
        String sex,
        String imageUrl,
        String breed,
        FollowedDogEntryDTO entry

) {}
