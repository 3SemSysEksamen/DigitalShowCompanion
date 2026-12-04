package org.example.backend.model.dto.ringDTO;
import java.util.List;

public record BreedListViewDTO(
        String breedName,
        List<ClassViewDTO> classes
) {
}
