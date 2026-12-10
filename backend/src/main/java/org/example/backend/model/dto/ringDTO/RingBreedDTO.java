package org.example.backend.model.dto.ringDTO;
import java.util.List;

public record RingBreedDTO(
        String breedName,
        List<RingClassDTO> classes
) {
}
