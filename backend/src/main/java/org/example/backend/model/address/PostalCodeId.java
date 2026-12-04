package org.example.backend.model.address;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record PostalCodeId(
        @Column(name = "country_code", length = 2) String countryCode,
        @Column(name = "postal_code", length = 10) String postalCode
) {}
