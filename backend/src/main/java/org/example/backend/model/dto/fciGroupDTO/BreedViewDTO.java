package org.example.backend.model.dto.fciGroupDTO;

import java.util.List;

public record BreedViewDTO(
        int id,
        String name,
        String imageUrl,
        List<String> rings
) {}
