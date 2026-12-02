package org.example.backend.model.dto.dogDTO;

import org.example.backend.model.Dog;
import org.example.backend.model.dto.breedDTO.BreedMapper;
import org.example.backend.model.dto.breederDTO.BreederMapper;
import org.example.backend.model.dto.fciGroupDTO.DogFCIGroupMapper;
import org.springframework.stereotype.Component;

@Component
public class DogMapper {
    private final DogFCIGroupMapper fciGroupMapper;
    private final BreederMapper breederMapper;

    public DogMapper(DogFCIGroupMapper fciGroupMapper, BreederMapper breederMapper) {
        this.fciGroupMapper = fciGroupMapper;
        this.breederMapper = breederMapper;
    }

    public DogDTO dogToDTO(Dog dog){
        return new DogDTO(
                dog.getName(),
                dog.getNickname(),
                dog.getBirthDate(),
                dog.getSex().toString(),
                dog.getColor(),
                dog.getPicture(),
                dog.getBreed().getName(),
                fciGroupMapper.dogFCIGroupToDTO(dog.getBreed().getFciGroup()),
                breederMapper.breederToDTO(dog.getBreeder())
        );
    }
}
