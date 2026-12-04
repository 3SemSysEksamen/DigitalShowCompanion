package org.example.backend.model.dto.showDTO;

import org.example.backend.model.show.VenueLocation;

import java.time.LocalTime;
import java.util.List;

public record RingDTO(
        int ringId,
        String ringName,
        VenueLocation location,
        LocalTime plannedStart,
        List<String> breedNames
)
{}
