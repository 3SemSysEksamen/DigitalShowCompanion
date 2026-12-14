package org.example.backend.model.dto.ringDTO;

import org.example.backend.model.dto.adressDTO.RingLocationDTO;
import org.example.backend.model.show.VenueLocation;

import java.time.LocalTime;
import java.util.List;

public record RingListItemDTO(
        int ringId,
        String ringName,
        RingLocationDTO location,
        LocalTime plannedStart,
        List<String> breedNames
)
{}
