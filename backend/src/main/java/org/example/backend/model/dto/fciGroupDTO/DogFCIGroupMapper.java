package org.example.backend.model.dto.fciGroupDTO;

import org.example.backend.model.FCIGroup;
import org.springframework.stereotype.Component;

@Component
public class DogFCIGroupMapper {
    public DogFCIGroupDTO dogFCIGroupToDTO(FCIGroup fciGroup){
        return new DogFCIGroupDTO(fciGroup.getFciGroupNumber(), fciGroup.getName());
    }
}
