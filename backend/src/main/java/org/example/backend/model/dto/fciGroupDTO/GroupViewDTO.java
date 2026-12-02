package org.example.backend.model.dto.fciGroupDTO;

import java.util.List;

public record GroupViewDTO(
        int groupNumber,
        String groupName,
        List<BreedViewDTO> breeds
) {}
