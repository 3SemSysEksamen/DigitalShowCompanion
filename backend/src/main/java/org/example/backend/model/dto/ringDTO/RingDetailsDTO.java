package org.example.backend.model.dto.ringDTO;
import org.example.backend.model.dto.adressDTO.RingLocationDTO;
import org.example.backend.model.dto.staff.JudgeDTO;
import org.example.backend.model.show.VenueLocation;

import java.time.Instant;
import java.time.LocalTime;
import java.util.List;

public record RingDetailsDTO(
        int id,
        String ringName,
        RingLocationDTO location,
        List<JudgeDTO> judgesInRing,
        Instant plannedStart,
        List<RingBreedDTO> breedsInRing
) {}
