package org.example.backend.model.dto.dogShow;

import org.example.backend.model.show.DogShow;
import org.springframework.stereotype.Component;

@Component
public class DogShowMapper {
        public DogShowDTO toSummaryDTO(DogShow show) {
            return new DogShowDTO(
            show.getId(),
            show.getName(),
            show.getStartDate(),
            show.getEndDate(),
            show.getShowType(),
            show.getOrganisation() != null ? show.getOrganisation().getName() : null,
            show.getVenue() != null ? show.getVenue().getName() : null
            );
        }
}

