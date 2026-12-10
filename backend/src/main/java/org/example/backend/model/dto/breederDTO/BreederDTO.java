package org.example.backend.model.dto.breederDTO;

import org.example.backend.model.address.Address;
import org.example.backend.model.dto.adressDTO.AddressDTO;

public record BreederDTO(
        String name,
        AddressDTO address,
        String phone,
        String link
) { }
