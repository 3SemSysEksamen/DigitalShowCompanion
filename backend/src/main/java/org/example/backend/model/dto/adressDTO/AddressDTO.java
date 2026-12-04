package org.example.backend.model.dto.adressDTO;

public record AddressDTO (
    String address,
    String postalCode,
    String city,
    String countryCode,
    String country
) { }
