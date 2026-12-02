package org.example.backend.model.dto.breedDTO;

import org.example.backend.model.Breed;
import org.example.backend.model.Dog;
import org.example.backend.model.dto.dogDTO.DogDTO;
import org.example.backend.model.dto.dogDTO.DogMapper;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class BreedMapper {
    DogMapper dogMapper;

    public BreedMapper(DogMapper dogMapper) {
        this.dogMapper = dogMapper;
    }

    public BreedDTO breedToDTO(Breed breed){
        List<DogDTO> dogDTOS = new ArrayList<>();
        for(Dog dog: breed.getDogs()){
            dogDTOS.add(dogMapper.dogToDTO(dog));
        }
        return new BreedDTO(
                breed.getName(),
                breed.getPicture(),
                dogDTOS
        );
    }
}
