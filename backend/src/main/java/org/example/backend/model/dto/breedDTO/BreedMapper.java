package org.example.backend.model.dto.breedDTO;

import org.example.backend.model.Breed;
import org.springframework.stereotype.Component;

@Component
public class BreedMapper {
    public BreedDTO breedToDTO(Breed breed){
        return new BreedDTO(
                breed.getName(),
                breed.getPicture()
        );
    }
}
