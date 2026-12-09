package org.example.backend.model.dto.followDTO;

import org.example.backend.model.show.Ring;
import org.springframework.stereotype.Component;

@Component
public class FollowedRingMapper {

    public FollowedRingDTO toDTO(Ring ring) {
        return new FollowedRingDTO(
                ring.getId(),
                ring.getRingName(),
                ring.getShowDay().getShowDate()
        );
    }
}