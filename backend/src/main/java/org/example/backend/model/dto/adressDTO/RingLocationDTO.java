package org.example.backend.model.dto.adressDTO;

public record RingLocationDTO(
        int ringLocationId,
        String ringLocationName,
        int venueId,
        String venueName,
        AddressDTO venueAddress
) { }
