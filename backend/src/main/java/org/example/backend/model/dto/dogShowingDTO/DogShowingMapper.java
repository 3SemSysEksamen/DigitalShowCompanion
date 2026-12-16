package org.example.backend.model.dto.dogShowingDTO;

import org.example.backend.model.show.DogShowing;
import org.example.backend.model.show.Ring;
import org.springframework.stereotype.Component;

@Component
public class DogShowingMapper {
    public DogShowingDTO DogShowingToDto(DogShowing dogShowing){
        Ring ring = dogShowing.getJudgingBlock().getRing();
        return new DogShowingDTO(
                ring.getId(),
                ring.getRingName(),
                ring.earliestPlannedStart(),
                dogShowing.getPlannedEntrance(),
                dogShowing.getActualEntrance(),
                dogShowing.isAbsent()
        );
    }
}
