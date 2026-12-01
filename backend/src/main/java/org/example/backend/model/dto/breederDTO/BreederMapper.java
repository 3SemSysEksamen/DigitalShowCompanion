package org.example.backend.model.dto.breederDTO;

import org.example.backend.model.Breeder;
import org.springframework.stereotype.Component;

@Component
public class BreederMapper {
    public BreederDTO breederToDTO(Breeder breeder){
        return new BreederDTO(
                breeder.getName(),
                breeder.getAdress(),
                breeder.getPhone(),
                breeder.getCountry()
        );
    }
}
