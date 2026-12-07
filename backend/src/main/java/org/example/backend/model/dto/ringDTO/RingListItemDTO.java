package org.example.backend.model.dto.ringDTO;

import org.example.backend.model.show.VenueLocation;

import java.time.LocalTime;
import java.util.List;

public record RingListItemDTO(
        int ringId,
        String ringName,
        VenueLocation location,
        LocalTime plannedStart,
        List<String> breedNames
)
{}
