package org.example.backend.model.dto.breederDTO;

import org.example.backend.model.address.Address;

public record BreederDTO(
        String name,
        Address address,
        String phone,
        String link
) { }
