
package org.example.backend.model.dto.showDTO;

import org.example.backend.model.show.JudgingBlock;
import org.example.backend.model.show.Ring;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class RingListMapper {
    public RingDTO ringToDTO(Ring ring) {

        LocalTime plannedStart = null;
        List<String> breedNames = new ArrayList<>();

        List<JudgingBlock> judgingBlocks = ring.getJudgingBlocks();

        for (JudgingBlock block : judgingBlocks) {

            if (block.getPlannedStart() != null) {
                if (plannedStart == null ||
                        block.getPlannedStart().isBefore(plannedStart)) {

                    plannedStart = block.getPlannedStart();
                }
            }

            String breedName = block.getBreed().getName();

            if (!breedNames.contains(breedName)) {
                breedNames.add(breedName);
            }
        }

        return new RingDTO(
                ring.getId(),
                ring.getRingName(),
                ring.getLocation(),
                plannedStart,
                breedNames
        );
    }
}
