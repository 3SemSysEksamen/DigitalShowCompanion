package org.example.backend.model.dto.breederDTO;

import org.example.backend.model.Breeder;
import org.example.backend.model.dto.adressDTO.AddressMapper;
import org.springframework.stereotype.Component;

@Component
public class BreederMapper {
    private final AddressMapper addressMapper;

    public BreederMapper(AddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }
    public BreederDTO breederToDTO(Breeder breeder){
        return new BreederDTO(
                breeder.getName(),
                addressMapper.addressToDTO(breeder.getAddress()),
                breeder.getPhone(),
                breeder.getLink()
        );
    }
}
