package org.example.backend.model.dto.adressDTO;

import org.example.backend.model.address.Address;
import org.example.backend.model.show.Ring;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public AddressMapper() {}

    public AddressDTO addressToDTO(Address a) {
        String shortAdress = "";
        shortAdress = (a.getStreetName() != null ? shortAdress + a.getStreetName() : shortAdress);
        shortAdress = (a.getHouseNumber() != null ? shortAdress + " " + a.getHouseNumber() : shortAdress);
        shortAdress = (a.getFloor() != null ? shortAdress + " " + a.getFloor() : shortAdress);
        shortAdress = (a.getDoor() != null ? shortAdress + " " + a.getDoor() : shortAdress);

        return new AddressDTO(
                shortAdress,
                a.getPostalCode().getPostalCodeName(),
                a.getPostalCode().getCity(),
                a.getPostalCode().getCountry().getCountryCode(),
                a.getPostalCode().getCountry().getName()

        );
    }

    public RingLocationDTO ringLocationToDTO(Ring ring) {

        return new RingLocationDTO(
                ring.getLocation().getId(),
                ring.getLocation().getName(),
                ring.getLocation().getVenue().getId(),
                ring.getLocation().getVenue().getName(),
                addressToDTO(ring.getLocation().getVenue().getAddress())
        );
    }
}
