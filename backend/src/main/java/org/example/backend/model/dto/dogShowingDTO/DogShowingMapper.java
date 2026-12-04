package org.example.backend.model.dto.dogShowingDTO;

import org.example.backend.model.show.DogShowing;
import org.springframework.stereotype.Component;

@Component
public class DogShowingMapper {
    public DogShowingDTO DogShowingToDto(DogShowing dogShowing){
        return new DogShowingDTO(
                dogShowing.getJudgingBlock().getRing().getRingName(),
                dogShowing.getPlannedEntrance()
        );
    }
}
